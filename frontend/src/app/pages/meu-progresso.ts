import { Component, inject, signal } from '@angular/core';
import { ApiService, mensagemErro } from '../core/api.service';
import { Matricula, StatusTopico } from '../core/models';

@Component({
  selector: 'app-meu-progresso',
  template: `
    <h1>Meu progresso</h1>
    @if (erro()) { <p class="erro">{{ erro() }}</p> }
    @for (m of matriculas(); track m.id) {
      <section class="card">
        <h3>{{ m.trilhaTitulo }} <span class="suave">&mdash; {{ m.percentual }}%</span>
          @if (m.concluidaEm) { <span class="ok">&#10003; concluida</span> }
        </h3>
        <div class="barra"><div [style.width.%]="m.percentual"></div></div>
        <table>
          <thead><tr><th>#</th><th>Topico</th><th>Status</th><th>Horas</th><th></th></tr></thead>
          <tbody>
            @for (t of m.topicos; track t.topicoId) {
              <tr>
                <td>{{ t.ordem }}</td>
                <td>{{ t.titulo }}</td>
                <td>{{ t.status }}</td>
                <td>{{ t.horasEstudadas }}h</td>
                <td>
                  @if (t.status === 'NAO_INICIADO') {
                    <button class="sec" (click)="mudar(m, t.topicoId, 'EM_ANDAMENTO', 0)">Iniciar</button>
                  } @else if (t.status === 'EM_ANDAMENTO') {
                    <button class="sec" (click)="mudar(m, t.topicoId, 'EM_ANDAMENTO', 1)">+1h</button>
                    <button (click)="mudar(m, t.topicoId, 'CONCLUIDO', 0)">Concluir</button>
                  }
                </td>
              </tr>
            }
          </tbody>
        </table>
      </section>
    } @empty {
      <p>Voce ainda nao esta em nenhuma trilha. Escolha uma na pagina de trilhas.</p>
    }
    <p><button class="sec" (click)="baixarRelatorio()">Ver meu relatorio (.md)</button></p>
    @if (relatorio()) { <pre>{{ relatorio() }}</pre> }
  `,
})
export class MeuProgressoPage {
  private api = inject(ApiService);

  matriculas = signal<Matricula[]>([]);
  erro = signal('');
  relatorio = signal('');

  constructor() { this.carregar(); }

  carregar() {
    this.api.minhasMatriculas().subscribe((l) => this.matriculas.set(l));
  }

  mudar(m: Matricula, topicoId: number, status: StatusTopico, horas: number) {
    this.erro.set('');
    this.api.atualizarProgresso(m.trilhaId, topicoId, status, horas).subscribe({
      // substitui so a matricula alterada (imutabilidade => o signal notifica a tela)
      next: (nova) => this.matriculas.update((l) => l.map((x) => (x.id === nova.id ? nova : x))),
      error: (e) => this.erro.set(mensagemErro(e)),
    });
  }

  baixarRelatorio() {
    this.api.relatorioMarkdown('meu-progresso.md').subscribe((md) => this.relatorio.set(md));
  }
}
