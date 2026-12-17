import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, output, signal } from '@angular/core';
import { AbstractControl, NonNullableFormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { CompensaApi, mensagemDeErro } from '../compensa-api';
import { Cooperativa } from '../modelos';

function cooperativasDiferentes(form: AbstractControl): ValidationErrors | null {
  const { origem, destino } = form.value;
  return origem && origem === destino ? { mesmaCooperativa: true } : null;
}

@Component({
  selector: 'app-nova-transferencia',
  imports: [ReactiveFormsModule],
  templateUrl: './nova-transferencia.html',
  styleUrl: './nova-transferencia.css',
})
export class NovaTransferenciaForm {
  private readonly api = inject(CompensaApi);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly cooperativas = input.required<Cooperativa[]>();
  readonly criada = output<void>();

  protected readonly enviando = signal(false);
  protected readonly erro = signal('');

  protected readonly form = this.fb.group(
    {
      origem: ['', Validators.required],
      destino: ['', Validators.required],
      valor: [null as number | null, [Validators.required, Validators.min(0.01)]],
    },
    { validators: cooperativasDiferentes },
  );

  protected enviar() {
    const { origem, destino, valor } = this.form.getRawValue();
    if (this.form.invalid || valor === null) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    this.erro.set('');
    this.api.criarTransferencia({ origem, destino, valor }).subscribe({
      next: () => {
        this.form.controls.valor.reset();
        this.enviando.set(false);
        this.criada.emit();
      },
      error: (erro: HttpErrorResponse) => {
        this.erro.set(mensagemDeErro(erro));
        this.enviando.set(false);
      },
    });
  }
}
