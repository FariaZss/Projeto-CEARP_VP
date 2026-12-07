package br.org.cearp;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import br.org.cearp.service.SenhaService;

/** Teste de unidade puro (não sobe o Quarkus nem precisa de MySQL). */
class SenhaServiceTest {

    private final SenhaService senhaService = new SenhaService();

    @Test
    void hashConfereComASenhaCerta() {
        String hash = senhaService.gerarHash("segredo123");
        assertTrue(senhaService.confere("segredo123", hash));
        assertFalse(senhaService.confere("outra", hash));
    }

    @Test
    void mesmaSenhaGeraHashesDiferentes() {
        assertNotEquals(senhaService.gerarHash("abc123"), senhaService.gerarHash("abc123"));
    }

    @Test
    void adminInicialDaMigracaoUsaSenhaAdmin123() {
        String hashDaMigracao =
                "pbkdf2_sha256$210000$xakwWnR8e2Ya6NEiH4cHqg==$67gD0KxNZHbRo7FlQaU8iXvZ+7tPV1tEzYwRgI14a60=";
        assertTrue(senhaService.confere("admin123", hashDaMigracao));
    }
}
