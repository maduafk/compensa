import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Cooperativa, Pagina, Transferencia } from '../modelos';
import { NomeCooperativaPipe } from '../nome-cooperativa.pipe';

@Component({
  selector: 'app-lista-transferencias',
  imports: [CurrencyPipe, DatePipe, NomeCooperativaPipe],
  templateUrl: './lista-transferencias.html',
  styleUrl: './lista-transferencias.css',
})
export class ListaTransferencias {
  readonly pagina = input.required<Pagina<Transferencia> | null>();
  readonly cooperativas = input.required<Cooperativa[]>();
  readonly mudouPagina = output<number>();
}
