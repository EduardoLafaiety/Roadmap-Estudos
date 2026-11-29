package br.com.roadmap.exception;

/** Violacao de regra de negocio -> HTTP 422. */
public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
