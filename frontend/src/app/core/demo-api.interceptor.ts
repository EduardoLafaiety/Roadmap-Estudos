import { HttpErrorResponse, HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { delay, of, throwError } from 'rxjs';
import { Matricula, Nivel, Papel, StatusTopico, Topico, Trilha } from './models';

/**
 * API SIMULADA - usada somente no build "demo" (GitHub Pages).
 * Reimplementa no navegador as regras de negocio do backend Java (RN01, RN03, RN04,
 * RN05, RN07, RN08, RN09) com dados no localStorage. Nao e seguranca real.
 */

interface UsuarioDb { id: number; nome: string; email: string; senha: string; papel: Papel; }
interface MatriculaDb { id: number; usuarioId: number; trilhaId: number; em: string; concluidaEm: string | null; }
interface ProgressoDb { matriculaId: number; topicoId: number; status: StatusTopico; horas: number; }
interface Db { usuarios: UsuarioDb[]; matriculas: MatriculaDb[]; progresso: ProgressoDb[]; seq: number; }

const CHAVE = 'roadmap.demo.db';

const SEED: [string, string, Nivel, [string, string, number][]][] = [
  ['Java do Zero ao Backend', 'Da logica de programacao ate uma API REST profissional com Spring Boot.', 'INICIANTE', [
    ['Logica de programacao', 'Variaveis, condicoes, lacos e funcoes.', 10],
    ['Orientacao a Objetos', 'Classes, encapsulamento, heranca, polimorfismo, interfaces.', 12],
    ['Java moderno', 'Records, streams, sealed classes, pattern matching, virtual threads.', 12],
    ['SQL e JPA', 'Modelagem relacional, JPA/Hibernate, transacoes.', 14],
    ['Spring Boot e API REST', 'Controllers, validacao, seguranca e testes.', 20]]],
  ['Angular para Iniciantes', 'TypeScript, componentes, servicos e consumo de API.', 'INICIANTE', [
    ['TypeScript essencial', 'Tipos, interfaces, modulos.', 8],
    ['Componentes e templates', 'Standalone components, binding, controle de fluxo.', 10],
    ['Servicos, HTTP e rotas', 'Injecao de dependencia, HttpClient, router, guards.', 12]]],
  ['Nuvem e DevOps', 'Docker, CI/CD, observabilidade e cloud.', 'AVANCADO', [
    ['Linux e Git', 'Terminal, versionamento, branches.', 8],
    ['Docker e Compose', 'Imagens, containers, redes e volumes.', 10],
    ['CI/CD', 'Pipelines com GitHub Actions.', 8],
    ['Cloud e observabilidade', 'Deploy em nuvem, logs, metricas e alertas.', 14]]],
];

let topicoSeq = 0;
const TRILHAS: Trilha[] = SEED.map(([titulo, descricao, nivel, tops], i) => {
  const topicos: Topico[] = tops.map(([t, d, h], j) => ({ id: ++topicoSeq, ordem: j + 1, titulo: t, descricao: d, horasEstimadas: h }));
  return { id: i + 1, titulo, descricao, nivel, publicada: true, topicos, totalHoras: topicos.reduce((s, t) => s + t.horasEstimadas, 0) };
});

function carregar(): Db {
  try {
    const salvo = localStorage.getItem(CHAVE);
    if (salvo) return JSON.parse(salvo);
  } catch { /* ignora e recria */ }
  return { usuarios: [{ id: 1, nome: 'Administrador', email: 'admin@roadmap.dev', senha: 'Admin@12345', papel: 'ADMIN' }], matriculas: [], progresso: [], seq: 1 };
}
const salvar = (db: Db) => localStorage.setItem(CHAVE, JSON.stringify(db));

class Erro {
  constructor(public status: number, public titulo: string, public detalhe: string) {}
}
const regra = (msg: string) => new Erro(422, 'Regra de negocio violada', msg);

function montar(db: Db, m: MatriculaDb): Matricula {
  const trilha = TRILHAS.find((t) => t.id === m.trilhaId)!;
  const topicos = trilha.topicos.map((t) => {
    const p = db.progresso.find((x) => x.matriculaId === m.id && x.topicoId === t.id);
    return { topicoId: t.id, ordem: t.ordem, titulo: t.titulo, status: p?.status ?? 'NAO_INICIADO' as StatusTopico, horasEstudadas: p?.horas ?? 0 };
  });
  const feitos = topicos.filter((t) => t.status === 'CONCLUIDO').length;
  return {
    id: m.id, trilhaId: trilha.id, trilhaTitulo: trilha.titulo, matriculadoEm: m.em, concluidaEm: m.concluidaEm,
    percentual: topicos.length ? Math.round((100 * feitos) / topicos.length) : 0, topicos,
  };
}

function token(u: UsuarioDb) {
  return { token: `demo.${u.id}`, tipo: 'Bearer', expiraEmSegundos: 7200, usuario: { id: u.id, nome: u.nome, email: u.email, papel: u.papel } };
}

function rotear(method: string, path: string, body: any, auth: string | null): unknown {
  const db = carregar();
  const uid = auth?.startsWith('Bearer demo.') ? Number(auth.slice(12)) : null;
  const usuario = db.usuarios.find((u) => u.id === uid) ?? null;
  const exigeLogin = () => { if (!usuario) throw new Erro(401, 'Nao autenticado', 'Faca login.'); return usuario; };
  const exigeAdmin = () => { if (exigeLogin().papel !== 'ADMIN') throw new Erro(403, 'Acesso negado', 'Somente administradores.'); };
  let m: RegExpMatchArray | null;

  if (method === 'POST' && path === '/api/auth/registro') {
    const email = String(body.email ?? '').trim().toLowerCase();
    if (!body.nome || !email.includes('@') || String(body.senha ?? '').length < 8)
      throw new Erro(400, 'Dados invalidos', 'Informe nome, e-mail valido e senha com 8+ caracteres.');
    if (db.usuarios.some((u) => u.email === email)) throw regra('RN01: ja existe um usuario com este e-mail.');
    const u: UsuarioDb = { id: ++db.seq, nome: body.nome.trim(), email, senha: body.senha, papel: 'ALUNO' };
    db.usuarios.push(u); salvar(db);
    return token(u);
  }
  if (method === 'POST' && path === '/api/auth/login') {
    const u = db.usuarios.find((x) => x.email === String(body.email ?? '').trim().toLowerCase() && x.senha === body.senha);
    if (!u) throw regra('Credenciais invalidas.');
    return token(u);
  }
  if (method === 'GET' && path === '/api/trilhas') return TRILHAS.filter((t) => t.publicada);
  if (method === 'GET' && (m = path.match(/^\/api\/trilhas\/(\d+)$/))) {
    const t = TRILHAS.find((x) => x.id === Number(m![1]));
    if (!t) throw new Erro(404, 'Recurso nao encontrado', `Trilha nao encontrado(a): ${m[1]}`);
    return t;
  }
  if (method === 'GET' && path === '/api/matriculas') {
    const u = exigeLogin();
    return db.matriculas.filter((x) => x.usuarioId === u.id).map((x) => montar(db, x));
  }
  if (method === 'POST' && (m = path.match(/^\/api\/matriculas\/trilha\/(\d+)$/))) {
    const u = exigeLogin();
    const trilha = TRILHAS.find((t) => t.id === Number(m![1]));
    if (!trilha) throw new Erro(404, 'Recurso nao encontrado', `Trilha nao encontrado(a): ${m[1]}`);
    if (!trilha.publicada) throw regra('RN08: a trilha ainda nao foi publicada.');
    if (db.matriculas.some((x) => x.usuarioId === u.id && x.trilhaId === trilha.id)) throw regra('RN03: voce ja esta matriculado nesta trilha.');
    const mat: MatriculaDb = { id: ++db.seq, usuarioId: u.id, trilhaId: trilha.id, em: new Date().toISOString(), concluidaEm: null };
    db.matriculas.push(mat); salvar(db);
    return montar(db, mat);
  }
  if (method === 'PUT' && (m = path.match(/^\/api\/matriculas\/trilha\/(\d+)\/topicos\/(\d+)$/))) {
    const u = exigeLogin();
    const mat = db.matriculas.find((x) => x.usuarioId === u.id && x.trilhaId === Number(m![1]));
    if (!mat) throw new Erro(404, 'Recurso nao encontrado', `Matricula nao encontrado(a): ${m[1]}`);
    const trilha = TRILHAS.find((t) => t.id === mat.trilhaId)!;
    const topico = trilha.topicos.find((t) => t.id === Number(m![2]));
    if (!topico) throw new Erro(404, 'Recurso nao encontrado', `Topico nao encontrado(a): ${m[2]}`);
    const status: StatusTopico = body.status;
    const horas = Number(body.horasAdicionais ?? 0);
    if (horas < 0) throw regra('RN04: as horas estudadas nao podem ser negativas.');
    const get = (id: number) => db.progresso.find((p) => p.matriculaId === mat.id && p.topicoId === id);
    if (status !== 'NAO_INICIADO' && topico.ordem > 1) {
      const ant = trilha.topicos[topico.ordem - 2];
      if (get(ant.id)?.status !== 'CONCLUIDO') throw regra(`RN07: conclua antes o topico ${ant.ordem} (${ant.titulo}).`);
    }
    let p = get(topico.id);
    if (!p) { p = { matriculaId: mat.id, topicoId: topico.id, status: 'NAO_INICIADO', horas: 0 }; db.progresso.push(p); }
    if (p.status === 'CONCLUIDO' && status !== 'CONCLUIDO') throw regra('RN05: um topico concluido nao pode ser reaberto.');
    p.status = status; p.horas += horas;
    const feitos = trilha.topicos.filter((t) => get(t.id)?.status === 'CONCLUIDO').length;
    if (!mat.concluidaEm && feitos === trilha.topicos.length) mat.concluidaEm = new Date().toISOString();  // RN09
    salvar(db);
    return montar(db, mat);
  }
  if (method === 'GET' && path === '/api/relatorios/resumo') { exigeAdmin(); return resumo(db); }
  if (method === 'GET' && path === '/api/relatorios/geral.md') { exigeAdmin(); return mdGeral(db); }
  if (method === 'GET' && path === '/api/relatorios/meu-progresso.md') {
    const u = exigeLogin();
    return mdMeu(db, u);
  }
  throw new Erro(404, 'Recurso nao encontrado', `${method} ${path}`);
}

function resumo(db: Db) {
  const total = db.matriculas.length;
  const conc = db.matriculas.filter((x) => x.concluidaEm).length;
  return {
    totalUsuarios: db.usuarios.length, totalTrilhas: TRILHAS.length, totalMatriculas: total, matriculasConcluidas: conc,
    horasEstudadas: db.progresso.reduce((s, p) => s + p.horas, 0), taxaConclusao: total ? Math.round((10000 * conc) / total) / 100 : 0,
  };
}

const agora = () => new Date().toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });

function mdGeral(db: Db): string {
  const r = resumo(db);
  const linhas = db.matriculas.map((x) => {
    const u = db.usuarios.find((y) => y.id === x.usuarioId)!;
    const t = TRILHAS.find((y) => y.id === x.trilhaId)!;
    return `| ${u.nome} | ${t.titulo} | ${new Date(x.em).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' })} | ${x.concluidaEm ? 'Concluida' : 'Em andamento'} |`;
  });
  return `# Relatorio Geral - RoadMap Estudos (DEMO)

Gerado em ${agora()}

## Indicadores

| Indicador | Valor |
|---|---|
| Usuarios | ${r.totalUsuarios} |
| Trilhas | ${r.totalTrilhas} |
| Matriculas | ${r.totalMatriculas} |
| Matriculas concluidas | ${r.matriculasConcluidas} |
| Horas estudadas (total) | ${r.horasEstudadas} |
| Taxa de conclusao | ${r.taxaConclusao.toFixed(2)}% |

## Matriculas

| Aluno | Trilha | Desde | Situacao |
|---|---|---|---|
${linhas.length ? linhas.join('\n') : '| - | - | - | - |'}
`;
}

function mdMeu(db: Db, u: UsuarioDb): string {
  let out = `# Meu progresso - ${u.email}\n\nGerado em ${agora()}\n\n`;
  const minhas = db.matriculas.filter((x) => x.usuarioId === u.id).map((x) => montar(db, x));
  if (!minhas.length) return out + 'Voce ainda nao esta matriculado em nenhuma trilha.\n';
  const icone = { CONCLUIDO: '[x]', EM_ANDAMENTO: '[~]', NAO_INICIADO: '[ ]' };
  for (const mt of minhas) {
    out += `## ${mt.trilhaTitulo} - ${mt.percentual}%\n\n| # | Topico | Status | Horas |\n|---|---|---|---|\n`;
    for (const t of mt.topicos) out += `| ${t.ordem} | ${t.titulo} | ${icone[t.status]} ${t.status} | ${t.horasEstudadas} |\n`;
    out += '\n';
  }
  return out;
}

export const demoApiInterceptor: HttpInterceptorFn = (req) => {
  const path = new URL(req.url, 'http://x').pathname;
  if (!path.startsWith('/api/')) return of(new HttpResponse({ status: 404 }));
  try {
    const corpo = rotear(req.method, path, req.body, req.headers.get('Authorization'));
    return of(new HttpResponse({ status: 200, body: corpo })).pipe(delay(120));
  } catch (e) {
    if (e instanceof Erro) {
      return throwError(() => new HttpErrorResponse({
        status: e.status, url: req.url, error: { title: e.titulo, detail: e.detalhe, status: e.status },
      })).pipe(delay(120));
    }
    throw e;
  }
};
