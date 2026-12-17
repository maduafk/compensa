import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';
import { Ciclo, Cooperativa, Saldo } from '../modelos';
import { NomeCooperativaPipe } from '../nome-cooperativa.pipe';

@Component({
  selector: 'app-saldos-ciclo',
  imports: [CurrencyPipe, DatePipe, NomeCooperativaPipe],
  templateUrl: './saldos-ciclo.html',
  styleUrl: './saldos-ciclo.css',
})
export class SaldosCiclo {
  readonly ciclo = input.required<Ciclo | null>();
  readonly cooperativas = input.required<Cooperativa[]>();
  readonly emAberto = input.required<number>();
  readonly bloqueado = input(false);
  readonly erro = input('');
  readonly fechar = output<void>();

  // o que precisa mudar de mão de verdade depois da compensação
  protected readonly totalLiquido = computed(() =>
    (this.ciclo()?.saldos ?? [])
      .filter((saldo) => saldo.liquido > 0)
      .reduce((total, saldo) => total + saldo.liquido, 0),
  );

  // se ninguém tinha nada pra descontar, o valor que sobra é igual ao total (0.005 é por causa do arredondamento)
  protected readonly teveDesconto = computed(
    () => (this.ciclo()?.totalBruto ?? 0) - this.totalLiquido() > 0.005,
  );

  private readonly maiorSaldo = computed(() =>
    Math.max(...(this.ciclo()?.saldos ?? []).map((saldo) => Math.abs(saldo.liquido)), 0),
  );

  // a maior barra ocupa metade da largura, as outras são proporcionais a ela
  protected larguraDaBarra(saldo: Saldo): number {
    return this.maiorSaldo() === 0 ? 0 : (Math.abs(saldo.liquido) / this.maiorSaldo()) * 50;
  }
}
