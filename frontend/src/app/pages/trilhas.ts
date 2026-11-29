import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { ApiService } from '../core/api.service';

@Component({
  selector: 'app-trilhas',
  imports: [RouterLink],
  template: `
    <h1>Trilhas de estudo</h1>
    @if (trilhas(); as lista) {
      <div class="grade">
        @for (t of lista; track t.id) {
          <article class="card">
            <span class="etiqueta">{{ t.nivel }}</span>
            <h3>{{ t.titulo }}</h3>
            <p class="suave">{{ t.descricao }}</p>
            <p class="suave">{{ t.topicos.length }} topicos &middot; {{ t.totalHoras }}h</p>
            <a class="btn" [routerLink]="['/trilhas', t.id]">Ver trilha</a>
          </article>
        } @empty {
          <p>Nenhuma trilha publicada ainda.</p>
        }
      </div>
    } @else {
      <p>Carregando...</p>
    }
  `,
})
export class TrilhasPage {
  // toSignal converte o Observable do HttpClient em signal; a assinatura e cancelada sozinha.
  trilhas = toSignal(inject(ApiService).trilhas());
}
