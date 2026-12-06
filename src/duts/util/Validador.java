package duts.util;

import duts.excepciones.ValidacionException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Validaciones centralizadas de los formularios (campos vacíos, formatos, rangos). */
public final class Validador {
    public static final long MONTO_MAXIMO = 10_000_000L;
    private Validador() { }

    public static String requerido(String campo, String valor) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty())
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        return valor.trim();
    }

    public static String codigo(String valor) throws ValidacionException {
        String v = requerido("Código", valor);
        if (!v.matches("[A-Za-z0-9]{3,15}"))
            throw new ValidacionException("El código debe tener de 3 a 15 letras o números, sin espacios.");
        return v;
    }

    public static String nombre(String valor) throws ValidacionException {
        String v = requerido("Nombre", valor);
        if (!v.matches("[\\p{L} .'-]{3,60}"))
            throw new ValidacionException("El nombre solo puede tener letras y espacios (3 a 60 caracteres).");
        return v;
    }

    public static String correo(String valor) throws ValidacionException {
        String v = requerido("Correo", valor);
        if (!v.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
            throw new ValidacionException("El correo no tiene un formato válido (ej: nombre@uts.edu.co).");
        return v;
    }

    public static String password(String valor) throws ValidacionException {
        if (valor == null || valor.isEmpty())
            throw new ValidacionException("El campo 'Contraseña' es obligatorio.");
        if (valor.length() < 6)
            throw new ValidacionException("La contraseña debe tener mínimo 6 caracteres.");
        return valor;
    }

    public static long enteroPositivo(String campo, String valor) throws ValidacionException {
        String v = requerido(campo, valor).replace(".", "").replace(",", "");
        try {
            long n = Long.parseLong(v);
            if (n <= 0) throw new ValidacionException("'" + campo + "' debe ser mayor que cero.");
            if (n > MONTO_MAXIMO) throw new ValidacionException("'" + campo + "' no puede superar " + MONTO_MAXIMO + ".");
            return n;
        } catch (NumberFormatException e) {
            throw new ValidacionException("'" + campo + "' debe ser un número entero.");
        }
    }

    /** El semestre debe estar entre 1 y 10. */
    public static int semestre(int valor) throws ValidacionException {
        if (valor < 1 || valor > 10)
            throw new ValidacionException("El semestre debe estar entre 1 y 10.");
        return valor;
    }

    public static LocalDate fecha(String valor) throws ValidacionException {
        String v = requerido("Fecha", valor);
        try {
            return LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            throw new ValidacionException("La fecha debe tener el formato yyyy-MM-dd (ej: 2026-11-20).");
        }
    }
}
