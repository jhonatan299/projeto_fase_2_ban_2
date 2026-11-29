package br.com.apostas.api.exception;

/**
 * Exceção lançada quando um documento procurado pelo _id não existe no banco.
 */
public class RegistroNaoEncontradoException extends RuntimeException {

    public RegistroNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
