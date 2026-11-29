package br.com.roadmap.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "matricula")
public class Matricula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trilha_id")
    private Trilha trilha;

    @Column(name = "matriculado_em", nullable = false)
    private LocalDateTime matriculadoEm = LocalDateTime.now();

    @Column(name = "concluida_em")
    private LocalDateTime concluidaEm;

    protected Matricula() {}

    public Matricula(Usuario usuario, Trilha trilha) {
        this.usuario = usuario;
        this.trilha = trilha;
    }

    public boolean isConcluida() { return concluidaEm != null; }

    public void concluir() {
        if (concluidaEm == null) concluidaEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Trilha getTrilha() { return trilha; }
    public LocalDateTime getMatriculadoEm() { return matriculadoEm; }
    public LocalDateTime getConcluidaEm() { return concluidaEm; }
}
