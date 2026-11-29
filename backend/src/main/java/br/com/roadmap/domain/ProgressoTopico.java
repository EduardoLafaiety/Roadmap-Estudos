package br.com.roadmap.domain;

import br.com.roadmap.domain.Enums.StatusTopico;
import br.com.roadmap.exception.RegraDeNegocioException;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "progresso_topico")
public class ProgressoTopico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "matricula_id")
    private Matricula matricula;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topico_id")
    private Topico topico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusTopico status = StatusTopico.NAO_INICIADO;

    @Column(name = "horas_estudadas", nullable = false)
    private int horasEstudadas;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm = LocalDateTime.now();

    protected ProgressoTopico() {}

    public ProgressoTopico(Matricula matricula, Topico topico) {
        this.matricula = matricula;
        this.topico = topico;
    }

    /**
     * RN04: horas registradas devem ser positivas.
     * RN05: nao e possivel voltar um topico CONCLUIDO para outro status.
     */
    public void atualizar(StatusTopico novoStatus, int horasAdicionais) {
        if (horasAdicionais < 0) {
            throw new RegraDeNegocioException("RN04: as horas estudadas nao podem ser negativas.");
        }
        if (status == StatusTopico.CONCLUIDO && novoStatus != StatusTopico.CONCLUIDO) {
            throw new RegraDeNegocioException("RN05: um topico concluido nao pode ser reaberto.");
        }
        this.status = novoStatus;
        this.horasEstudadas += horasAdicionais;
        this.atualizadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Matricula getMatricula() { return matricula; }
    public Topico getTopico() { return topico; }
    public StatusTopico getStatus() { return status; }
    public int getHorasEstudadas() { return horasEstudadas; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
