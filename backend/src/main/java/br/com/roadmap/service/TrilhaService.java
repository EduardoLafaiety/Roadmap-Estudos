package br.com.roadmap.service;

import br.com.roadmap.domain.Trilha;
import br.com.roadmap.exception.NaoEncontradoException;
import br.com.roadmap.repository.Repositorios.TrilhaRepository;
import br.com.roadmap.web.dto.Dtos.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TrilhaService {

    private final TrilhaRepository trilhas;

    public TrilhaService(TrilhaRepository trilhas) {
        this.trilhas = trilhas;
    }

    @Transactional(readOnly = true)
    public List<TrilhaResponse> listarPublicadas() {
        return trilhas.findByPublicadaTrue().stream().map(TrilhaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public TrilhaResponse buscar(Long id) {
        return TrilhaResponse.de(obter(id));
    }

    @Transactional
    public TrilhaResponse criar(TrilhaRequest req) {
        return TrilhaResponse.de(trilhas.save(new Trilha(req.titulo(), req.descricao(), req.nivel())));
    }

    @Transactional
    public TrilhaResponse adicionarTopico(Long trilhaId, TopicoRequest req) {
        var trilha = obter(trilhaId);
        trilha.adicionarTopico(req.titulo(), req.descricao(), req.horasEstimadas());
        return TrilhaResponse.de(trilhas.save(trilha));
    }

    @Transactional
    public TrilhaResponse publicar(Long trilhaId) {
        var trilha = obter(trilhaId);
        trilha.publicar();
        return TrilhaResponse.de(trilha);
    }

    Trilha obter(Long id) {
        return trilhas.findWithTopicosById(id).orElseThrow(() -> new NaoEncontradoException("Trilha", id));
    }
}
