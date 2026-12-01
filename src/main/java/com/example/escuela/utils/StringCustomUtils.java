package com.example.escuela.utils;

import com.example.escuela.exceptions.DatoInvalidoException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class StringCustomUtils {

    private StringCustomUtils() {
    }

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String localDateAString(LocalDate fecha) {

        return fecha == null ? null : fecha.format(FORMATO);
    }

    public static void validarNoVacio(String texto, String mensaje) {

        if (texto == null || texto.isBlank()) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarTamanio(
            String texto, Integer min, Integer max, String mensaje) {

        validarNoVacio(texto, mensaje);

        if (texto.length() < min || texto.length() > max) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarTelefono(String telefono, String mensaje) {

        validarNoVacio(telefono, mensaje);

        if (!telefono.matches("^[0-9]{10}$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarFormatoHora(String hora, String mensaje) {

        validarNoVacio(hora, mensaje);

        if (!hora.matches("^([01][0-9]|2[0-3]):[0-5][0-9]$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static void validarEmail(String email, String mensaje) {

        validarTamanio(email, 5, 100, mensaje);

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    public static String normalizarTexto(String texto) {

        return texto.strip()
                .toLowerCase(Locale.ROOT)
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u")
                .replace("ü", "u")
                .replace("ñ", "n");
    }
}