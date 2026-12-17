import { Pipe, PipeTransform } from '@angular/core';
import { Cooperativa } from './modelos';

@Pipe({ name: 'nomeCooperativa' })
export class NomeCooperativaPipe implements PipeTransform {
  transform(codigo: string, cooperativas: Cooperativa[]): string {
    return cooperativas.find((cooperativa) => cooperativa.codigo === codigo)?.nome ?? codigo;
  }
}
