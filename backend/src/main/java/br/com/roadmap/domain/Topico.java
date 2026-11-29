package br.com.roadmap.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "topico")
public class Topico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trilha_id")
    private Trilha trilha;

    @Column(nullable = false)
    private int ordem;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 1000)
    private String descricao;

    @Column(name = "horas_estimadas", nullable = false)
    private int horasEstimadas;

    protected Topico() {}

    Topico(Trilha trilha, int ordem, String titulo, String descricao, int horasEstimadas) {
        this.trilha = trilha;
        this.ordem = ordem;
        this.titulo = titulo;
        this.descricao = descricao;
        this.horasEstimadas = horasEstimadas;
    }

    public Long getId() { return id; }
    public Trilha getTrilha() { return trilha; }
    public int getOrdem() { return ordem; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public int getHorasEstimadas() { return horasEstimadas; }
}
