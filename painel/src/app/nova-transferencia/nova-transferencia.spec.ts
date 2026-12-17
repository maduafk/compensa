import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { NovaTransferenciaForm } from './nova-transferencia';

describe('NovaTransferenciaForm', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
  });

  async function montar() {
    const fixture = TestBed.createComponent(NovaTransferenciaForm);
    fixture.componentRef.setInput('cooperativas', [
      { codigo: '0101', nome: 'Coop Cerrado' },
      { codigo: '0202', nome: 'Coop Ipê' },
    ]);
    await fixture.whenStable();
    return fixture.nativeElement as HTMLElement;
  }

  function preencher(tela: HTMLElement, origem: string, destino: string, valor: string) {
    const campos = tela.querySelectorAll<HTMLInputElement | HTMLSelectElement>('select, input');
    [origem, destino, valor].forEach((conteudo, i) => {
      campos[i].value = conteudo;
      campos[i].dispatchEvent(new Event(i < 2 ? 'change' : 'input'));
    });
    tela.querySelector('form')!.dispatchEvent(new Event('submit'));
  }

  it('deve enviar a transferência preenchida', async () => {
    preencher(await montar(), '0101', '0202', '10.5');

    const chamada = http.expectOne('/api/transferencias');
    expect(chamada.request.body).toEqual({ origem: '0101', destino: '0202', valor: 10.5 });
  });

  it('não deve enviar quando origem e destino são iguais', async () => {
    preencher(await montar(), '0101', '0101', '10');

    http.expectNone('/api/transferencias');
  });
});
