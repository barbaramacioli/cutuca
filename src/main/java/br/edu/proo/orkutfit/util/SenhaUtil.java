package br.edu.proo.orkutfit.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class SenhaUtil {

    private static final String ALGORITMO = "SHA-256";

    private SenhaUtil() {
    }

    public static String gerarHash(String senha) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITMO);
            byte[] bytes = digest.digest(senha.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo " + ALGORITMO + " indisponível.", e);
        }
    }

    public static boolean confere(String senhaDigitada, String hashSalvo) {
        return gerarHash(senhaDigitada).equals(hashSalvo);
    }
}