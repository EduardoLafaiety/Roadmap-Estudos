import { Component, inject, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ApiService } from '../core/api.service';

@Component({
  selector: 'app-admin',
  template: `
    <h1>Painel administrativo</h1>
    @if (resumo(); as r) {
      <div class="grade">
        <div class="card"><div class="suave">Usuarios</div><h2>{{ r.totalUsuarios }}</h2></div>
        <div class="card"><div class="suave">Trilhas</div><h2>{{ r.totalTrilhas }}</h2></div>
        <div class="card"><div class="suave">Matriculas</div><h2>{{ r.totalMatriculas }}</h2></div>
        <div class="card"><div class="suave">Taxa de conclusao</div><h2>{{ r.taxaConclusao }}%</h2></div>
        <div class="card"><div class="suave">Horas estudadas</div><h2>{{ r.horasEstudadas }}</h2></div>
      </div>
    }
    <p><button (click)="gerar()">Gerar relatorio geral (.md)</button></p>
    @if (md()) { <pre>{{ md() }}</pre> }
  `,
})
export class AdminPage {
  private api = inject(ApiService);
  resumo = toSignal(this.api.resumo());
  md = signal('');

  gerar() { this.api.relatorioMarkdown('geral.md').subscribe((t) => this.md.set(t)); }
}
