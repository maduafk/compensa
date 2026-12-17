export interface Cooperativa {
  codigo: string;
  nome: string;
}

export interface NovaTransferencia {
  origem: string;
  destino: string;
  valor: number;
}

export interface Transferencia extends NovaTransferencia {
  id: string;
  status: 'PENDENTE' | 'COMPENSADA';
  criadaEm: string;
}

export interface Pagina<T> {
  content: T[];
  page: { number: number; totalPages: number; totalElements: number };
}

export interface Saldo {
  cooperativa: string;
  pagar: number;
  receber: number;
  liquido: number;
}

export interface Ciclo {
  id: string;
  fechadoEm: string;
  totalBruto: number;
  saldos: Saldo[];
}
