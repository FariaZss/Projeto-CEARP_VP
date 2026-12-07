package br.org.cearp.exception;

import java.util.stream.Collectors;

import jakarta.annotation.Priority;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/** Erros de Bean Validation (@NotBlank, @NotNull...) viram 400 no formato padrão. */
@Provider
@Priority(Priorities.USER)
public class ValidacaoExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException e) {
        String mensagem = e.getConstraintViolations().stream()
                .map(ValidacaoExceptionMapper::descrever)
                .sorted()
                .collect(Collectors.joining("; "));
        return Response.status(400)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErroResponse(400, mensagem))
                .build();
    }

    private static String descrever(ConstraintViolation<?> v) {
        String caminho = v.getPropertyPath().toString();
        int ponto = caminho.lastIndexOf('.');
        String campo = ponto >= 0 ? caminho.substring(ponto + 1) : caminho;
        return campo + ": " + v.getMessage();
    }
}
