package br.com.roadmap.service;

import br.com.roadmap.domain.Enums.StatusTopico;
import br.com.roadmap.repository.Repositorios.*;
import br.com.roadmap.web.dto.Dtos.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gera relatorios em JSON e em Markdown (.md). */
@Service
public class RelatorioService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final UsuarioRepository usuarios;
    private final TrilhaRepository trilhas;
    private final MatriculaRepository matriculas;
    private final ProgressoRepository progressos;
    private final MatriculaService matriculaService;

    public RelatorioService(UsuarioRepository usuarios, TrilhaRepository trilhas, MatriculaRepository matriculas,
                            ProgressoRepository progressos, MatriculaService matriculaService) {
        this.usuarios = usuarios;
        this.trilhas = trilhas;
        this.matriculas = matriculas;
        this.progressos = progressos;
        this.matriculaService = matriculaService;
    }

    @Transactional(readOnly = true)
    public ResumoGeral resumo() {
        long total = matriculas.count();
        long concluidas = matriculas.findAll().stream().filter(m -> m.isConcluida()).count();
        double taxa = total == 0 ? 0 : Math.round(10000.0 * concluidas / total) / 100.0;
        return new ResumoGeral(usuarios.count(), trilhas.count(), total, concluidas,
                progressos.totalHorasEstudadas(), taxa);
    }

    /** Relatorio administrativo em Markdown. Usa Text Blocks (Java 15+). */
    @Transactional(readOnly = true)
    public String resumoMarkdown() {
        var r = resumo();
        var linhas = matriculas.findAll().stream()
                .map(m -> "| %s | %s | %s | %s |".formatted(
                        m.getUsuario().getNome(), m.getTrilha().getTitulo(),
                        m.getMatriculadoEm().format(FMT),
                        m.isConcluida() ? "Concluida" : "Em andamento"))
                .collect(Collectors.joining("\n"));
        return """
                # Relatorio Geral - RoadMap Estudos

                Gerado em %s

                ## Indicadores

                | Indicador | Valor |
                |---|---|
                | Usuarios | %d |
                | Trilhas | %d |
                | Matriculas | %d |
                | Matriculas concluidas | %d |
                | Horas estudadas (total) | %d |
                | Taxa de conclusao | %.2f%% |

                ## Matriculas

                | Aluno | Trilha | Desde | Situacao |
                |---|---|---|---|
                %s
                """.formatted(LocalDateTime.now().format(FMT), r.totalUsuarios(), r.totalTrilhas(),
                r.totalMatriculas(), r.matriculasConcluidas(), r.horasEstudadas(), r.taxaConclusao(),
                linhas.isEmpty() ? "| - | - | - | - |" : linhas);
    }

    /** Relatorio pessoal do aluno em Markdown. */
    @Transactional(readOnly = true)
    public String meuProgressoMarkdown(Long usuarioId, String nome) {
        var sb = new StringBuilder("# Meu progresso - %s%n%nGerado em %s%n%n"
                .formatted(nome, LocalDateTime.now().format(FMT)));
        var lista = matriculaService.minhas(usuarioId);
        if (lista.isEmpty()) {
            return sb.append("Voce ainda nao esta matriculado em nenhuma trilha.\n").toString();
        }
        for (var m : lista) {
            sb.append("## %s - %d%%%n%n".formatted(m.trilhaTitulo(), m.percentual()));
            sb.append("| # | Topico | Status | Horas |\n|---|---|---|---|\n");
            for (var t : m.topicos()) {
                String icone = switch (t.status()) {
                    case CONCLUIDO -> "[x]";
                    case EM_ANDAMENTO -> "[~]";
                    case NAO_INICIADO -> "[ ]";
                };
                sb.append("| %d | %s | %s %s | %d |%n".formatted(t.ordem(), t.titulo(), icone, t.status(), t.horasEstudadas()));
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
