package br.com.roadmap.web.dto;

import br.com.roadmap.domain.*;
import br.com.roadmap.domain.Enums.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTOs como Java Records (Java 16+): imutaveis, sem boilerplate, ideais para JSON.
 * A API nunca expoe entidades JPA diretamente.
 */
public final class Dtos {
    private Dtos() {}

    // ---------- entrada ----------
    public record RegistroRequest(
            @NotBlank @Size(max = 120) String nome,
            @NotBlank @Email @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 72) String senha) {}

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String senha) {}

    public record TrilhaRequest(
            @NotBlank @Size(max = 150) String titulo,
            @NotBlank @Size(max = 1000) String descricao,
            @NotNull Nivel nivel) {}

    public record TopicoRequest(
            @NotBlank @Size(max = 150) String titulo,
            @Size(max = 1000) String descricao,
            @Min(1) @Max(200) int horasEstimadas) {}

    public record ProgressoRequest(@NotNull StatusTopico status, @Min(0) @Max(100) int horasAdicionais) {}

    // ---------- saida ----------
    public record TokenResponse(String token, String tipo, long expiraEmSegundos, UsuarioResponse usuario) {}

    public record UsuarioResponse(Long id, String nome, String email, Papel papel) {
        public static UsuarioResponse de(Usuario u) {
            return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getPapel());
        }
    }

    public record TopicoResponse(Long id, int ordem, String titulo, String descricao, int horasEstimadas) {
        public static TopicoResponse de(Topico t) {
            return new TopicoResponse(t.getId(), t.getOrdem(), t.getTitulo(), t.getDescricao(), t.getHorasEstimadas());
        }
    }

    public record TrilhaResponse(Long id, String titulo, String descricao, Nivel nivel,
                                 boolean publicada, int totalHoras, List<TopicoResponse> topicos) {
        public static TrilhaResponse de(Trilha t) {
            return new TrilhaResponse(t.getId(), t.getTitulo(), t.getDescricao(), t.getNivel(), t.isPublicada(),
                    t.totalHorasEstimadas(), t.getTopicos().stream().map(TopicoResponse::de).toList());
        }
    }

    public record ProgressoTopicoResponse(Long topicoId, int ordem, String titulo, StatusTopico status, int horasEstudadas) {}

    public record MatriculaResponse(Long id, Long trilhaId, String trilhaTitulo, LocalDateTime matriculadoEm,
                                    LocalDateTime concluidaEm, int percentual,
                                    List<ProgressoTopicoResponse> topicos) {}

    // ---------- relatorios ----------
    public record ResumoGeral(long totalUsuarios, long totalTrilhas, long totalMatriculas,
                              long matriculasConcluidas, long horasEstudadas, double taxaConclusao) {}
}
