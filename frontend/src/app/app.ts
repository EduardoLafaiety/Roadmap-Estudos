import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="topo">
      <a class="marca" routerLink="/trilhas">RoadMap Estudos</a>
      <nav>
        <a routerLink="/trilhas" routerLinkActive="ativo">Trilhas</a>
        @if (auth.logado()) {
          <a routerLink="/meu-progresso" routerLinkActive="ativo">Meu progresso</a>
        }
        @if (auth.admin()) {
          <a routerLink="/admin" routerLinkActive="ativo">Admin</a>
        }
      </nav>
      <div class="usuario">
        @if (auth.usuario(); as u) {
          <span>{{ u.nome }}</span>
          <button class="link" (click)="auth.sair()">Sair</button>
        } @else {
          <a routerLink="/login">Entrar</a>
        }
      </div>
    </header>
    <main><router-outlet /></main>
  `,
})
export class App {
  protected auth = inject(AuthService);
}
