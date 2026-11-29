package br.com.roadmap.repository;

import br.com.roadmap.domain.*;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Interfaces Spring Data: o Spring gera a implementacao em tempo de execucao. */
public final class Repositorios {
    private Repositorios() {}

    public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
        Optional<Usuario> findByEmail(String email);
        boolean existsByEmail(String email);
    }

    public interface TrilhaRepository extends JpaRepository<Trilha, Long> {
        @EntityGraph(attributePaths = "topicos") // evita o problema N+1
        List<Trilha> findByPublicadaTrue();

        @EntityGraph(attributePaths = "topicos")
        Optional<Trilha> findWithTopicosById(Long id);
    }

    public interface TopicoRepository extends JpaRepository<Topico, Long> {}

    public interface MatriculaRepository extends JpaRepository<Matricula, Long> {
        boolean existsByUsuarioIdAndTrilhaId(Long usuarioId, Long trilhaId);

        @EntityGraph(attributePaths = {"trilha", "trilha.topicos"})
        List<Matricula> findByUsuarioId(Long usuarioId);

        @EntityGraph(attributePaths = {"trilha", "trilha.topicos"})
        Optional<Matricula> findByUsuarioIdAndTrilhaId(Long usuarioId, Long trilhaId);

        @EntityGraph(attributePaths = {"usuario", "trilha"})
        List<Matricula> findAll();
    }

    public interface ProgressoRepository extends JpaRepository<ProgressoTopico, Long> {
        List<ProgressoTopico> findByMatriculaId(Long matriculaId);

        Optional<ProgressoTopico> findByMatriculaIdAndTopicoId(Long matriculaId, Long topicoId);

        @Query("select coalesce(sum(p.horasEstudadas), 0) from ProgressoTopico p")
        long totalHorasEstudadas();
    }
}
