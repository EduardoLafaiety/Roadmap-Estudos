import { Routes } from '@angular/router';
import { adminGuard, logadoGuard } from './core/guards';

// loadComponent = lazy loading: cada pagina vira um "chunk" baixado so quando necessario.
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'trilhas' },
  { path: 'login', loadComponent: () => import('./pages/login').then((m) => m.LoginPage) },
  { path: 'trilhas', loadComponent: () => import('./pages/trilhas').then((m) => m.TrilhasPage) },
  { path: 'trilhas/:id', loadComponent: () => import('./pages/trilha-detalhe').then((m) => m.TrilhaDetalhePage) },
  { path: 'meu-progresso', canActivate: [logadoGuard], loadComponent: () => import('./pages/meu-progresso').then((m) => m.MeuProgressoPage) },
  { path: 'admin', canActivate: [adminGuard], loadComponent: () => import('./pages/admin').then((m) => m.AdminPage) },
  { path: '**', redirectTo: 'trilhas' },
];
