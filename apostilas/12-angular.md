# 12 - Angular

**Objetivo:** construir uma SPA organizada, consumindo a API do backend.

## 1. SPA

*Single Page Application*: o navegador baixa a aplicação uma vez; as "páginas" são trocadas via JavaScript, sem recarregar. Os dados vêm da API em JSON.

## 2. Estrutura do projeto

```
frontend/src/
├── main.ts            ponto de entrada (bootstrapApplication)
├── styles.css         estilos globais
└── app/
    ├── app.ts         componente raiz (menu + <router-outlet>)
    ├── app.config.ts  providers globais (rotas, HttpClient, interceptor)
    ├── app.routes.ts  mapa de rotas (lazy loading)
    ├── core/          serviços, guards, interceptor, modelos
    └── pages/         telas
```

## 3. Componente

Peça de interface = **classe TypeScript + template HTML (+ CSS)**.

```ts
@Component({
  selector: 'app-trilhas',
  imports: [RouterLink],
  template: `@for (t of trilhas(); track t.id) { <h3>{{ t.titulo }}</h3> }`,
})
export class TrilhasPage {
  trilhas = toSignal(inject(ApiService).trilhas());
}
```
*Standalone components*: cada componente declara o que importa (sem NgModules).

## 4. Template

| Sintaxe | Função |
|---|---|
| `{{ valor }}` | interpolação |
| `[propriedade]="expr"` | binding para o DOM/componente |
| `(evento)="metodo()"` | reage a evento |
| `[(ngModel)]="campo"` | binding bidirecional (FormsModule) |
| `@if (...) {} @else {}` | condicional |
| `@for (x of lista; track x.id) {} @empty {}` | repetição (o `track` é obrigatório) |

## 5. Signals (estado reativo)

```ts
contador = signal(0);
dobro = computed(() => this.contador() * 2);     // derivado
inc() { this.contador.update(v => v + 1); }
```
- Ler: `contador()`. Escrever: `.set()` / `.update()`.
- `computed` recalcula só quando as dependências mudam.
- `effect` para efeitos colaterais (use com moderação).
- `toSignal(observable)` e `toObservable(signal)` conectam com RxJS.
- `input()` recebe dados do pai (e parâmetros de rota com `withComponentInputBinding`).

## 6. Injeção de dependência

```ts
private api = inject(ApiService);
@Injectable({ providedIn: 'root' }) export class ApiService {}   // singleton da app
```

## 7. HTTP

`provideHttpClient(withInterceptors([authInterceptor]))`. O **interceptor** adiciona o JWT e trata 401:

```ts
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const token = inject(AuthService).token();
  return next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req);
};
```

## 8. Rotas, lazy loading e guards

```ts
{ path: 'admin', canActivate: [adminGuard],
  loadComponent: () => import('./pages/admin').then(m => m.AdminPage) }
```
- **Lazy loading**: o código da página só é baixado quando visitada (ver chunks no `ng build`).
- **Guard**: retorna `true` ou redireciona. **Atenção**: guard é conveniência de UX; a **segurança real está no backend**.

## 9. Formulários

Este projeto usa *template-driven* (`ngModel`) pela simplicidade. Para formulários complexos, use **Reactive Forms** (`FormGroup`, validadores, `valueChanges`).

## 10. Comandos do CLI

```powershell
npm install
npm start                 # ng serve com proxy para o backend
npx ng build              # build de produção em dist/
npx ng generate component pages/perfil
```

## 11. Proxy de desenvolvimento

`proxy.conf.json` manda `/api` para `http://localhost:8080`. O navegador pensa que tudo é a mesma origem → sem CORS no dev. Em produção, o nginx faz o mesmo papel.

## 12. Boas práticas

- Componentes pequenos e focados; lógica de dados em serviços.
- Estado imutável (`update(l => l.map(...))`).
- Sempre `track` em `@for`.
- Tipar tudo (`models.ts`).
- Nunca confiar no front para segurança.
- Acessibilidade: `label` ligado a `input`, contraste, navegação por teclado.

## 13. Onde ver no projeto

| Tema | Arquivo |
|---|---|
| Signals de sessão | `core/auth.service.ts` |
| Interceptor | `core/auth.interceptor.ts` |
| Guards | `core/guards.ts` |
| Lazy routes | `app.routes.ts` |
| Atualização otimista/imutável | `pages/meu-progresso.ts` |

## 14. Exercícios

1. Crie a página `/perfil` mostrando nome e e-mail do usuário logado.
2. Exiba uma mensagem "Parabéns!" quando `percentual === 100`.
3. Adicione um filtro por nível em `/trilhas` usando `signal` + `computed`.
4. Troque o formulário de login por Reactive Forms com validação visual.
5. Crie a tela de admin para criar trilha e adicionar tópicos (use os endpoints ADMIN).
6. Adicione um indicador de carregamento global usando um interceptor e um signal.

## Checklist

- [ ] Crio componentes standalone
- [ ] Uso signals e `@for/@if`
- [ ] Criei uma rota protegida
