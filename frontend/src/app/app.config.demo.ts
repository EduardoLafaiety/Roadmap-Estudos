import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { authInterceptor } from './core/auth.interceptor';
import { demoApiInterceptor } from './core/demo-api.interceptor';
import { MODO_DEMO } from './core/demo';

/** Substitui app.config.ts no build "demo" (ver angular.json > fileReplacements). */
export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()),
    // o interceptor demo vem POR ULTIMO: recebe a requisicao ja com o JWT e responde sem rede
    provideHttpClient(withInterceptors([authInterceptor, demoApiInterceptor])),
    { provide: MODO_DEMO, useValue: true },
  ],
};
