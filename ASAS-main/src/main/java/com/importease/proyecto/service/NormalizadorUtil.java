package com.importease.proyecto.service;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Utilidad para normalizacion, limpieza y reparacion de textos visuales.
 */
public class NormalizadorUtil {

    private static final String[] TELECOM_PREFIXES = {
        "851713", "851714", "851718", "851761", "851762", "851769",
        "851771", "851779", "8525", "8526", "8527", "8528"
    };
    private static final String[] RESTRICTED_PREFIXES = {"2106", "3004", "1209", "3303", "3304", "4407", "9018"};

    public static boolean looksRestricted(String hsCode) {
        if (hsCode == null) {
            return false;
        }
        if (isTelecomCode(hsCode)) {
            return true;
        }
        for (String prefix : RESTRICTED_PREFIXES) {
            if (hsCode.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isTelecomCode(String hsCode) {
        if (hsCode == null) {
            return false;
        }
        for (String prefix : TELECOM_PREFIXES) {
            if (hsCode.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    public static String normalizar(String descripcion) {
        if (descripcion == null) {
            return "";
        }

        String texto = repararTextoVisual(descripcion)
            .toLowerCase(Locale.ROOT)
            .trim();

        texto = Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "");

        return texto
            .replaceAll("[^a-z0-9\\s]", " ")
            .replaceAll("\\b(pcs|pc|units|unit|kg|gr|g|ml|l|cm|m|in|oz|lb|pack|pk|set|ctn|box|unidades|unidad|kilos|gramos|litros)\\b", " ")
            .replaceAll("\\b\\d+[a-z]*\\b", " ")
            .replaceAll("\\b[a-z]*\\d+[a-z]*\\b", " ")
            .replaceAll("\\s+", " ")
            .trim();
    }

    public static String repararTextoVisual(String texto) {
        if (texto == null || texto.isEmpty()) {
            return "";
        }

        String reparado = texto;
        if (pareceMojibake(texto)) {
            String intentoUtf8 = new String(texto.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
            if (scoreMojibake(intentoUtf8) <= scoreMojibake(texto)) {
                reparado = intentoUtf8;
            }
        }

        return reparado
            .replace("ÃƒÂ¡", "á")
            .replace("ÃƒÂ©", "é")
            .replace("ÃƒÂ­", "í")
            .replace("ÃƒÂ³", "ó")
            .replace("ÃƒÂº", "ú")
            .replace("ÃƒÂ±", "ñ")
            .replace("ÃƒÂ¼", "ü")
            .replace("Ãƒâ€šÂ¡", "¡")
            .replace("Ãƒâ€šÂ¿", "¿")
            .replace("Ã‚¡", "¡")
            .replace("Ã‚¿", "¿")
            .replace("Ã¡", "á")
            .replace("Ã©", "é")
            .replace("Ã­", "í")
            .replace("Ã³", "ó")
            .replace("Ãº", "ú")
            .replace("Ã±", "ñ")
            .replace("Ã¼", "ü")
            .replace("Ã", "Á")
            .replace("Ã‰", "É")
            .replace("Ã", "Í")
            .replace("Ã“", "Ó")
            .replace("Ãš", "Ú")
            .replace("Ã‘", "Ñ")
            .replace("Ãœ", "Ü")
            .replace("Â¡", "¡")
            .replace("Â¿", "¿")
            .replace("â†’", "→")
            .replace("â†", "←")
            .replace("â€¦", "…")
            .replace("âœ“", "✓")
            .replace("âœ”", "✓")
            .replace("âœ–", "✕")
            .replace("\uFFFD", "");
    }

    private static boolean pareceMojibake(String texto) {
        return texto.contains("Ã") || texto.contains("Â") || texto.contains("â") || texto.contains("\uFFFD");
    }

    private static int scoreMojibake(String texto) {
        if (texto == null || texto.isEmpty()) {
            return 0;
        }
        int score = 0;
        for (int i = 0; i < texto.length(); i++) {
            char ch = texto.charAt(i);
            if (ch == 'Ã' || ch == 'Â' || ch == 'â' || ch == '\uFFFD') {
                score++;
            }
        }
        return score;
    }
}
