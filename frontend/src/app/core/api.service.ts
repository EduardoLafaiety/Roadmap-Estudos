import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Matricula, ResumoGeral, StatusTopico, Trilha } from './models';

/** Unico ponto de contato com a API REST. Os componentes nunca chamam HttpClient direto. */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  trilhas() { return this.http.get<Trilha[]>('/api/trilhas'); }
  trilha(id: number) { return this.http.get<Trilha>(`/api/trilhas/${id}`); }

  minhasMatriculas() { return this.http.get<Matricula[]>('/api/matriculas'); }
  matricular(trilhaId: number) { return this.http.post<Matricula>(`/api/matriculas/trilha/${trilhaId}`, {}); }
  atualizarProgresso(trilhaId: number, topicoId: number, status: StatusTopico, horasAdicionais: number) {
    return this.http.put<Matricula>(`/api/matriculas/trilha/${trilhaId}/topicos/${topicoId}`, { status, horasAdicionais });
  }

  resumo() { return this.http.get<ResumoGeral>('/api/relatorios/resumo'); }
  relatorioMarkdown(caminho: 'meu-progresso.md' | 'geral.md') {
    return this.http.get(`/api/relatorios/${caminho}`, { responseType: 'text' });
  }
}

/** Extrai a mensagem do ProblemDetail (RFC 7807) devolvido pelo backend. */
export function mensagemErro(e: any): string {
  return e?.error?.detail ?? e?.error?.title ?? 'Nao foi possivel concluir a operacao.';
}
