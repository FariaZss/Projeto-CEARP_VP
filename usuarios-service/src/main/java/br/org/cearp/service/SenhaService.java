package br.org.cearp.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Feito com auxílio de IA para entender como criptografar senhas corretamente.
 * 
 * Hash de senha com PBKDF2-HMAC-SHA256 (só JDK, sem dependência extra).
 * Formato gravado: pbkdf2_sha256$iteracoes$salt$hash (Base64).
 * 
 * Gera o hash das senhas e confere se uma senha bate com o hash gravado. Onde cada senha mesmo que igual,
 * gere um hash diferente. 
 * 
 * Salt aleatorio é um conceito de criptografia que adiciona um valor aleatorio imprevisivel antes de calcular o hash.
 */
@ApplicationScoped
public class SenhaService {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIXO = "pbkdf2_sha256";
    private static final int ITERACOES = 210_000;
    private static final int BYTES_SALT = 16;
    private static final int BITS_HASH = 256;

    private final SecureRandom random = new SecureRandom();

    public String gerarHash(String senha) {
        byte[] salt = new byte[BYTES_SALT];
        random.nextBytes(salt);
        byte[] hash = pbkdf2(senha.toCharArray(), salt, ITERACOES);
        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIXO + "$" + ITERACOES + "$" + b64.encodeToString(salt) + "$" + b64.encodeToString(hash);
    }

    public boolean confere(String senha, String hashGravado) {
        if (senha == null || hashGravado == null) {
            return false;
        }
        String[] partes = hashGravado.split("\\$");
        if (partes.length != 4 || !PREFIXO.equals(partes[0])) {
            return false;
        }
        int iteracoes = Integer.parseInt(partes[1]);
        byte[] salt = Base64.getDecoder().decode(partes[2]);
        byte[] esperado = Base64.getDecoder().decode(partes[3]);
        byte[] calculado = pbkdf2(senha.toCharArray(), salt, iteracoes);
        return MessageDigest.isEqual(esperado, calculado);
    }

    private static byte[] pbkdf2(char[] senha, byte[] salt, int iteracoes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha, salt, iteracoes, BITS_HASH);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Falha ao calcular hash de senha", e);
        }
    }
}
