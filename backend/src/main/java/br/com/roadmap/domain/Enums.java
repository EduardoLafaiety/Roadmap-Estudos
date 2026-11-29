package br.com.roadmap.domain;

/**
 * Enums ficam juntos aqui por didatica. Em projetos grandes, cada um tem seu arquivo.
 */
public final class Enums {
    private Enums() {}

    public enum Papel { ALUNO, ADMIN }

    public enum Nivel { INICIANTE, INTERMEDIARIO, AVANCADO }

    public enum StatusTopico { NAO_INICIADO, EM_ANDAMENTO, CONCLUIDO }
}
