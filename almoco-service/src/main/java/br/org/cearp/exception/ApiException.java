package br.org.cearp.exception;

/**
 * Erro de negócio com o status HTTP que deve ser devolvido ao cliente.
 * Convertido em {codigo, mensagem} pelo {@link ApiExceptionMapper}.
 */
public class ApiException extends RuntimeException {

    private final int status;

    public ApiException(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }

    public static ApiException naoEncontrado(String mensagem) {
        return new ApiException(404, mensagem);
    }

    public static ApiException conflito(String mensagem) {
        return new ApiException(409, mensagem);
    }

    public static ApiException requisicaoInvalida(String mensagem) {
        return new ApiException(400, mensagem);
    }

    public static ApiException indisponivel(String mensagem) {
        return new ApiException(503, mensagem);
    }
}
