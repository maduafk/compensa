import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Ciclo, Cooperativa, NovaTransferencia, Pagina, Transferencia } from './modelos';

@Service()
export class CompensaApi {
  private readonly http = inject(HttpClient);

  listarCooperativas() {
    return this.http.get<Cooperativa[]>('/api/cooperativas');
  }

  listarTransferencias(pagina: number) {
    return this.http.get<Pagina<Transferencia>>('/api/transferencias', { params: { page: pagina } });
  }

  criarTransferencia(nova: NovaTransferencia) {
    return this.http.post<Transferencia>('/api/transferencias', nova);
  }

  // vem null quando ainda não fechou nenhum ciclo
  buscarUltimoCiclo() {
    return this.http.get<Ciclo | null>('/api/ciclos/ultimo');
  }

  contarEmAberto() {
    return this.http.get<{ quantidade: number }>('/api/ciclos/em-aberto');
  }

  fecharCiclo() {
    return this.http.post<Ciclo>('/api/ciclos', null);
  }
}

// a api manda o motivo do erro no campo detail
export function mensagemDeErro(erro: HttpErrorResponse): string {
  return erro.error?.detail ?? 'Não consegui falar com o servidor. Tenta de novo daqui a pouco.';
}
