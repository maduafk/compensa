import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EMPTY, Subject, catchError, forkJoin, merge, switchMap, tap, timer } from 'rxjs';
import { CompensaApi, mensagemDeErro } from './compensa-api';
import { ListaTransferencias } from './lista-transferencias/lista-transferencias';
import { Ciclo, Cooperativa, Pagina, Transferencia } from './modelos';
import { NovaTransferenciaForm } from './nova-transferencia/nova-transferencia';
import { SaldosCiclo } from './saldos-ciclo/saldos-ciclo';

const INTERVALO_ATUALIZACAO_MS = 3000;

@Component({
  selector: 'app-root',
  imports: [NovaTransferenciaForm, ListaTransferencias, SaldosCiclo],
  templateUrl: './app.html',
})
export class App {
  private readonly api = inject(CompensaApi);
  private readonly atualizarAgora = new Subject<void>();

  protected readonly cooperativas = signal<Cooperativa[]>([]);
  protected readonly transferencias = signal<Pagina<Transferencia> | null>(null);
  protected readonly ciclo = signal<Ciclo | null>(null);
  protected readonly emAberto = signal(0);
  protected readonly transferenciasFora = signal(false);
  protected readonly compensacaoFora = signal(false);
  protected readonly fechando = signal(false);
  protected readonly erroAoFechar = signal('');
  private readonly pagina = signal(0);

  constructor() {
    // o status muda depois, quando a mensagem volta pelo rabbit, por isso fica buscando de tempo em tempo
    merge(timer(0, INTERVALO_ATUALIZACAO_MS), this.atualizarAgora)
      .pipe(
        switchMap(() => merge(this.buscarTransferencias(), this.buscarCompensacao())),
        takeUntilDestroyed(),
      )
      .subscribe();
  }

  protected atualizar() {
    this.atualizarAgora.next();
  }

  protected mudarPagina(pagina: number) {
    this.pagina.set(pagina);
    this.atualizar();
  }

  protected fecharCiclo() {
    this.fechando.set(true);
    this.erroAoFechar.set('');
    this.api.fecharCiclo().subscribe({
      next: (ciclo) => {
        this.ciclo.set(ciclo);
        this.emAberto.set(0);
        this.fechando.set(false);
        this.atualizar();
      },
      error: (erro: HttpErrorResponse) => {
        this.erroAoFechar.set(mensagemDeErro(erro));
        this.fechando.set(false);
      },
    });
  }

  // cada serviço é buscado separado, se um cair a outra metade da tela continua funcionando.
  // o catchError fica aqui dentro pra um erro não parar o timer
  private buscarTransferencias() {
    return forkJoin({
      cooperativas: this.api.listarCooperativas(),
      pagina: this.api.listarTransferencias(this.pagina()),
    }).pipe(
      tap(({ cooperativas, pagina }) => {
        this.cooperativas.set(cooperativas);
        this.transferencias.set(pagina);
        this.transferenciasFora.set(false);
      }),
      catchError(() => {
        this.transferenciasFora.set(true);
        return EMPTY;
      }),
    );
  }

  private buscarCompensacao() {
    return forkJoin({
      ciclo: this.api.buscarUltimoCiclo(),
      emAberto: this.api.contarEmAberto(),
    }).pipe(
      tap(({ ciclo, emAberto }) => {
        this.ciclo.set(ciclo);
        this.emAberto.set(emAberto.quantidade);
        this.compensacaoFora.set(false);
      }),
      catchError(() => {
        this.compensacaoFora.set(true);
        return EMPTY;
      }),
    );
  }
}
