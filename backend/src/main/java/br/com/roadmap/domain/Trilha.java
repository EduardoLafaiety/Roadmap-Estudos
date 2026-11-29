package br.com.roadmap.domain;

import br.com.roadmap.domain.Enums.Nivel;
import br.com.roadmap.exception.RegraDeNegocioException;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "trilha")
public class Trilha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Nivel nivel;

    @Column(nullable = false)
    private boolean publicada;

    @OneToMany(mappedBy = "trilha", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<Topico> topicos = new ArrayList<>();

    protected Trilha() {}

    public Trilha(String titulo, String descricao, Nivel nivel) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.nivel = nivel;
    }

    /** RN06: uma trilha so pode ser publicada se tiver ao menos um topico. */
    public void publicar() {
        if (topicos.isEmpty()) {
            throw new RegraDeNegocioException("RN06: a trilha precisa ter ao menos um topico para ser publicada.");
        }
        this.publicada = true;
    }

    /** RN02: a ordem dos topicos e sequencial (1, 2, 3...). O novo topico entra no final. */
    public Topico adicionarTopico(String titulo, String descricao, int horasEstimadas) {
        var topico = new Topico(this, topicos.size() + 1, titulo, descricao, horasEstimadas);
        topicos.add(topico);
        return topico;
    }

    public int totalHorasEstimadas() {
        return topicos.stream().mapToInt(Topico::getHorasEstimadas).sum();
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public Nivel getNivel() { return nivel; }
    public boolean isPublicada() { return publicada; }
    public List<Topico> getTopicos() { return topicos; }
}
