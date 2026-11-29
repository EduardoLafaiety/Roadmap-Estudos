// Tipos que espelham os DTOs (records Java) da API.
export type Papel = 'ALUNO' | 'ADMIN';
export type Nivel = 'INICIANTE' | 'INTERMEDIARIO' | 'AVANCADO';
export type StatusTopico = 'NAO_INICIADO' | 'EM_ANDAMENTO' | 'CONCLUIDO';

export interface Usuario { id: number; nome: string; email: string; papel: Papel; }
export interface TokenResponse { token: string; tipo: string; expiraEmSegundos: number; usuario: Usuario; }

export interface Topico { id: number; ordem: number; titulo: string; descricao: string; horasEstimadas: number; }
export interface Trilha {
  id: number; titulo: string; descricao: string; nivel: Nivel;
  publicada: boolean; totalHoras: number; topicos: Topico[];
}

export interface ProgressoTopico {
  topicoId: number; ordem: number; titulo: string; status: StatusTopico; horasEstudadas: number;
}
export interface Matricula {
  id: number; trilhaId: number; trilhaTitulo: string; matriculadoEm: string;
  concluidaEm: string | null; percentual: number; topicos: ProgressoTopico[];
}

export interface ResumoGeral {
  totalUsuarios: number; totalTrilhas: number; totalMatriculas: number;
  matriculasConcluidas: number; horasEstudadas: number; taxaConclusao: number;
}
