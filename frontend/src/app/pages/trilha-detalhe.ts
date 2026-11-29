import { Component, computed, inject, input, numberAttribute, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { Router } from '@angular/router';
import { switchMap } from 'rxjs';
import { ApiService, mensagemErro } from '../core/api.service';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-trilha-detalhe',
  template: `
    @if (trilha(); as t) {
      <span class="etiqueta">{{ t.nivel }}</span>
      <h1>{{ t.titulo }}</h1>
      <p>{{ t.descricao }}</p>
      <p class="suave">{{ t.topicos.length }} topicos &middot; {{ t.totalHoras }}h estimadas</p>

      @if (mensagem()) { <p [class]="sucesso() ? 'ok' : 'erro'">{{ mensagem() }}</p> }
      <p><button (click)="matricular()" [disabled]="!auth.logado()">
        {{ auth.logado() ? 'Matricular-me' : 'Entre para se matricular' }}
      </button></p>

      @for (tp of t.topicos; track tp.id) {
        <div class="card">
          <strong>{{ tp.ordem }}. {{ tp.titulo }}</strong>
          <span class="suave"> &middot; {{ tp.horasEstimadas }}h</span>
          <p class="suave">{{ tp.descricao }}</p>
        </div>
      }
    }
  `,
})
export class TrilhaDetalhePage {
  private api = inject(ApiService);
  private router = inject(Router);
  protected auth = inject(AuthService);

  // Route param vira input (withComponentInputBinding esta habilitado em app.config).
  id = input.required({ transform: numberAttribute });
  trilha = toSignal(toObservable(this.id).pipe(switchMap((id) => this.api.trilha(id))));

  mensagem = signal('');
  sucesso = signal(false);

  matricular() {
    this.api.matricular(this.id()).subscribe({
      next: () => this.router.navigate(['/meu-progresso']),
      error: (e) => { this.sucesso.set(false); this.mensagem.set(mensagemErro(e)); },
    });
  }
}
