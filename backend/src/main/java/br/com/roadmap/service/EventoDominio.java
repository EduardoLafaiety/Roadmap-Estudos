package br.com.roadmap.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Sealed interface (Java 17): o compilador conhece TODOS os tipos de evento possiveis,
 * entao o switch abaixo nao precisa de "default" e quebra a compilacao se esquecermos um caso.
 */
public sealed interface EventoDominio {

    record UsuarioRegistrado(Long usuarioId, String nome) implements EventoDominio {}

    record TrilhaConcluida(Long usuarioId, Long trilhaId, String tituloTrilha) implements EventoDominio {}

    @Component
    class Ouvinte {
        private static final Logger log = LoggerFactory.getLogger(Ouvinte.class);

        @EventListener
        void aoOcorrer(EventoDominio evento) {
            // Pattern matching for switch (Java 21) + record patterns
            switch (evento) {
                case UsuarioRegistrado(var id, var nome) ->
                        log.info("Novo aluno registrado: {} (id={})", nome, id);
                case TrilhaConcluida(var uid, var tid, var titulo) ->
                        log.info("Parabens! Usuario {} concluiu a trilha '{}' (id={}). Certificado liberado.", uid, titulo, tid);
            }
        }
    }
}
