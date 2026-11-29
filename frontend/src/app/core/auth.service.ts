import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { TokenResponse, Usuario } from './models';

const CHAVE = 'roadmap.sessao';

/**
 * Guarda a sessao em um *signal* (estado reativo). Qualquer componente que leia
 * `auth.usuario()` e atualizado automaticamente quando o login/logout acontece.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  private sessao = signal<TokenResponse | null>(this.carregar());

  readonly usuario = computed<Usuario | null>(() => this.sessao()?.usuario ?? null);
  readonly token = computed(() => this.sessao()?.token ?? null);
  readonly logado = computed(() => this.sessao() !== null);
  readonly admin = computed(() => this.sessao()?.usuario.papel === 'ADMIN');

  login(email: string, senha: string) {
    return this.http.post<TokenResponse>('/api/auth/login', { email, senha }).pipe(tap((s) => this.salvar(s)));
  }

  registrar(nome: string, email: string, senha: string) {
    return this.http.post<TokenResponse>('/api/auth/registro', { nome, email, senha }).pipe(tap((s) => this.salvar(s)));
  }

  sair() {
    localStorage.removeItem(CHAVE);
    this.sessao.set(null);
    this.router.navigate(['/login']);
  }

  private salvar(s: TokenResponse) {
    localStorage.setItem(CHAVE, JSON.stringify(s));
    this.sessao.set(s);
  }

  private carregar(): TokenResponse | null {
    try {
      return JSON.parse(localStorage.getItem(CHAVE) ?? 'null');
    } catch {
      return null;
    }
  }
}
