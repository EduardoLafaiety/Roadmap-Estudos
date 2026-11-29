import { InjectionToken } from '@angular/core';

/** true apenas no build "demo" (GitHub Pages), onde a API e simulada no navegador. */
export const MODO_DEMO = new InjectionToken<boolean>('MODO_DEMO', {
  providedIn: 'root',
  factory: () => false,
});
