package br.com.roadmap.web;

import br.com.roadmap.service.*;
import br.com.roadmap.web.dto.Dtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/** Todos os controllers ficam aqui por didatica; a camada web so traduz HTTP <-> servicos. */
public final class Controllers {
    private Controllers() {}

    @RestController
    @RequestMapping("/api/auth")
    public static class AuthController {
        private final AuthService auth;
        public AuthController(AuthService auth) { this.auth = auth; }

        @PostMapping("/registro")
        @ResponseStatus(HttpStatus.CREATED)
        public TokenResponse registrar(@Valid @RequestBody RegistroRequest req) { return auth.registrar(req); }

        @PostMapping("/login")
        public TokenResponse login(@Valid @RequestBody LoginRequest req) { return auth.login(req); }
    }

    @RestController
    @RequestMapping("/api/trilhas")
    public static class TrilhaController {
        private final TrilhaService service;
        public TrilhaController(TrilhaService service) { this.service = service; }

        @GetMapping
        public List<TrilhaResponse> listar() { return service.listarPublicadas(); }

        @GetMapping("/{id}")
        public TrilhaResponse buscar(@PathVariable Long id) { return service.buscar(id); }

        @PostMapping
        @PreAuthorize("hasRole('ADMIN')")
        @ResponseStatus(HttpStatus.CREATED)
        public TrilhaResponse criar(@Valid @RequestBody TrilhaRequest req) { return service.criar(req); }

        @PostMapping("/{id}/topicos")
        @PreAuthorize("hasRole('ADMIN')")
        @ResponseStatus(HttpStatus.CREATED)
        public TrilhaResponse adicionarTopico(@PathVariable Long id, @Valid @RequestBody TopicoRequest req) {
            return service.adicionarTopico(id, req);
        }

        @PostMapping("/{id}/publicar")
        @PreAuthorize("hasRole('ADMIN')")
        public TrilhaResponse publicar(@PathVariable Long id) { return service.publicar(id); }
    }

    @RestController
    @RequestMapping("/api/matriculas")
    public static class MatriculaController {
        private final MatriculaService service;
        public MatriculaController(MatriculaService service) { this.service = service; }

        @GetMapping
        public List<MatriculaResponse> minhas(@AuthenticationPrincipal Jwt jwt) {
            return service.minhas(usuarioId(jwt));
        }

        @PostMapping("/trilha/{trilhaId}")
        @ResponseStatus(HttpStatus.CREATED)
        public MatriculaResponse matricular(@AuthenticationPrincipal Jwt jwt, @PathVariable Long trilhaId) {
            return service.matricular(usuarioId(jwt), trilhaId);
        }

        @PutMapping("/trilha/{trilhaId}/topicos/{topicoId}")
        public MatriculaResponse progresso(@AuthenticationPrincipal Jwt jwt, @PathVariable Long trilhaId,
                                           @PathVariable Long topicoId, @Valid @RequestBody ProgressoRequest req) {
            return service.atualizarProgresso(usuarioId(jwt), trilhaId, topicoId, req);
        }
    }

    @RestController
    @RequestMapping("/api/relatorios")
    public static class RelatorioController {
        private final RelatorioService service;
        public RelatorioController(RelatorioService service) { this.service = service; }

        @GetMapping("/resumo")
        @PreAuthorize("hasRole('ADMIN')")
        public ResumoGeral resumo() { return service.resumo(); }

        @GetMapping(value = "/geral.md", produces = "text/markdown;charset=UTF-8")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<String> geral() { return markdown("relatorio-geral.md", service.resumoMarkdown()); }

        @GetMapping(value = "/meu-progresso.md", produces = "text/markdown;charset=UTF-8")
        public ResponseEntity<String> meu(@AuthenticationPrincipal Jwt jwt) {
            return markdown("meu-progresso.md",
                    service.meuProgressoMarkdown(usuarioId(jwt), jwt.getClaimAsString("email")));
        }

        private ResponseEntity<String> markdown(String arquivo, String corpo) {
            return ResponseEntity.ok()
                    .header("Content-Disposition", "inline; filename=\"" + arquivo + "\"")
                    .contentType(MediaType.parseMediaType("text/markdown;charset=UTF-8"))
                    .body(corpo);
        }
    }

    static Long usuarioId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
