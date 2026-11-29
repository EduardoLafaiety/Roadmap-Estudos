package br.com.roadmap.service;

import br.com.roadmap.domain.*;
import br.com.roadmap.domain.Enums.StatusTopico;
import br.com.roadmap.exception.NaoEncontradoException;
import br.com.roadmap.exception.RegraDeNegocioException;
import br.com.roadmap.repository.Repositorios.*;
import br.com.roadmap.web.dto.Dtos.*;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculas;
    private final ProgressoRepository progressos;
    private final TrilhaRepository trilhas;
    private final UsuarioRepository usuarios;
    private final ApplicationEventPublisher eventos;

    public MatriculaService(MatriculaRepository matriculas, ProgressoRepository progressos,
                            TrilhaRepository trilhas, UsuarioRepository usuarios,
                            ApplicationEventPublisher eventos) {
        this.matriculas = matriculas;
        this.progressos = progressos;
        this.trilhas = trilhas;
        this.usuarios = usuarios;
        this.eventos = eventos;
    }

    @Transactional
    public MatriculaResponse matricular(Long usuarioId, Long trilhaId) {
        var trilha = trilhas.findWithTopicosById(trilhaId)
                .orElseThrow(() -> new NaoEncontradoException("Trilha", trilhaId));
        // RN08: so e possivel se matricular em trilha publicada
        if (!trilha.isPublicada()) {
            throw new RegraDeNegocioException("RN08: a trilha ainda nao foi publicada.");
        }
        // RN03: uma matricula por usuario/trilha
        if (matriculas.existsByUsuarioIdAndTrilhaId(usuarioId, trilhaId)) {
            throw new RegraDeNegocioException("RN03: voce ja esta matriculado nesta trilha.");
        }
        var usuario = usuarios.findById(usuarioId).orElseThrow(() -> new NaoEncontradoException("Usuario", usuarioId));
        var matricula = matriculas.save(new Matricula(usuario, trilha));
        return montar(matricula, List.of());
    }

    @Transactional(readOnly = true)
    public List<MatriculaResponse> minhas(Long usuarioId) {
        return matriculas.findByUsuarioId(usuarioId).stream()
                .map(m -> montar(m, progressos.findByMatriculaId(m.getId())))
                .toList();
    }

    @Transactional
    public MatriculaResponse atualizarProgresso(Long usuarioId, Long trilhaId, Long topicoId, ProgressoRequest req) {
        var matricula = matriculas.findByUsuarioIdAndTrilhaId(usuarioId, trilhaId)
                .orElseThrow(() -> new NaoEncontradoException("Matricula", trilhaId));
        var topicos = matricula.getTrilha().getTopicos();
        var topico = topicos.stream().filter(t -> t.getId().equals(topicoId)).findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Topico", topicoId));

        var existentes = progressos.findByMatriculaId(matricula.getId()).stream()
                .collect(Collectors.toMap(p -> p.getTopico().getId(), Function.identity()));

        // RN07: so e possivel iniciar/concluir um topico se o anterior estiver CONCLUIDO
        if (req.status() != StatusTopico.NAO_INICIADO && topico.getOrdem() > 1) {
            var anterior = topicos.get(topico.getOrdem() - 2);
            var progAnterior = existentes.get(anterior.getId());
            if (progAnterior == null || progAnterior.getStatus() != StatusTopico.CONCLUIDO) {
                throw new RegraDeNegocioException(
                        "RN07: conclua antes o topico " + anterior.getOrdem() + " (" + anterior.getTitulo() + ").");
            }
        }

        var progresso = existentes.computeIfAbsent(topicoId, id -> new ProgressoTopico(matricula, topico));
        progresso.atualizar(req.status(), req.horasAdicionais());
        progressos.save(progresso);

        // RN09: trilha concluida quando todos os topicos estiverem CONCLUIDOS
        long concluidos = existentes.values().stream().filter(p -> p.getStatus() == StatusTopico.CONCLUIDO).count();
        if (!matricula.isConcluida() && concluidos == topicos.size()) {
            matricula.concluir();
            eventos.publishEvent(new EventoDominio.TrilhaConcluida(
                    usuarioId, trilhaId, matricula.getTrilha().getTitulo()));
        }
        return montar(matricula, List.copyOf(existentes.values()));
    }

    /** Monta o DTO cruzando topicos da trilha com o progresso (topico sem registro = NAO_INICIADO). */
    MatriculaResponse montar(Matricula m, List<ProgressoTopico> lista) {
        Map<Long, ProgressoTopico> porTopico = lista.stream()
                .collect(Collectors.toMap(p -> p.getTopico().getId(), Function.identity()));
        var itens = m.getTrilha().getTopicos().stream().map(t -> {
            var p = porTopico.get(t.getId());
            return new ProgressoTopicoResponse(t.getId(), t.getOrdem(), t.getTitulo(),
                    p == null ? StatusTopico.NAO_INICIADO : p.getStatus(),
                    p == null ? 0 : p.getHorasEstudadas());
        }).toList();
        long feitos = itens.stream().filter(i -> i.status() == StatusTopico.CONCLUIDO).count();
        int pct = itens.isEmpty() ? 0 : (int) Math.round(100.0 * feitos / itens.size());
        return new MatriculaResponse(m.getId(), m.getTrilha().getId(), m.getTrilha().getTitulo(),
                m.getMatriculadoEm(), m.getConcluidaEm(), pct, itens);
    }
}
