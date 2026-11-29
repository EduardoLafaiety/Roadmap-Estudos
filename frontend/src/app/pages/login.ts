import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { mensagemErro } from '../core/api.service';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <div class="card" style="max-width: 380px; margin: 0 auto">
      <h2>{{ modoRegistro() ? 'Criar conta' : 'Entrar' }}</h2>
      <form (ngSubmit)="enviar()">
        @if (modoRegistro()) {
          <label for="nome">Nome</label>
          <input id="nome" name="nome" [(ngModel)]="nome" required />
        }
        <label for="email">E-mail</label>
        <input id="email" name="email" type="email" [(ngModel)]="email" required />
        <label for="senha">Senha (minimo 8 caracteres)</label>
        <input id="senha" name="senha" type="password" [(ngModel)]="senha" required minlength="8" />
        @if (erro()) { <p class="erro">{{ erro() }}</p> }
        <p><button type="submit" [disabled]="carregando()">{{ modoRegistro() ? 'Cadastrar' : 'Entrar' }}</button></p>
      </form>
      <button class="link" (click)="modoRegistro.set(!modoRegistro())">
        {{ modoRegistro() ? 'Ja tenho conta' : 'Quero me cadastrar' }}
      </button>
    </div>
  `,
})
export class LoginPage {
  private auth = inject(AuthService);
  private router = inject(Router);

  modoRegistro = signal(false);
  carregando = signal(false);
  erro = signal('');
  nome = '';
  email = '';
  senha = '';

  enviar() {
    this.carregando.set(true);
    this.erro.set('');
    const req = this.modoRegistro()
      ? this.auth.registrar(this.nome, this.email, this.senha)
      : this.auth.login(this.email, this.senha);
    req.subscribe({
      next: () => this.router.navigate(['/trilhas']),
      error: (e) => { this.erro.set(mensagemErro(e)); this.carregando.set(false); },
    });
  }
}
