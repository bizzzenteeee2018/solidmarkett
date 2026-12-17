package solidmarkett.validacion;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public final class Validador {

    private static final int DIAS_ANTICIPACION = 2;
    private static final int LARGO_MAXIMO_NOMBRE = 60;
    private static final int PARES_MINIMOS = 1;
    private static final int PARES_MAXIMOS = 30;
    private static final Pattern CODIGO = Pattern.compile("SM-\\d{4}");
    private static final Pattern TELEFONO = Pattern.compile("\\+?\\d{8,15}");
    private static final Pattern NUMERO_DE_PARES = Pattern.compile("\\d{1,2}");
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Validador() {
    }

    public static <T> T obligatorio(T valor, String mensaje) {
        if (valor == null) {
            throw new ValidacionException(mensaje);
        }
        return valor;
    }

    public static String nombre(String valor) {
        String nombre = Objects.toString(valor, "").trim();
        if (nombre.isEmpty()) {
            throw new ValidacionException("El nombre del cliente es obligatorio.");
        }
        if (nombre.length() > LARGO_MAXIMO_NOMBRE) {
            throw new ValidacionException("El nombre del cliente no puede tener más de "
                    + LARGO_MAXIMO_NOMBRE + " caracteres.");
        }
        return nombre;
    }

    public static String telefono(String valor) {
        String telefono = Objects.toString(valor, "").replace(" ", "").trim();
        if (!TELEFONO.matcher(telefono).matches()) {
            throw new ValidacionException("El teléfono debe tener entre 8 y 15 dígitos y puede empezar con +.");
        }
        return telefono;
    }

    public static String codigo(String valor) {
        String codigo = Objects.toString(valor, "").trim().toUpperCase(Locale.ROOT);
        if (!CODIGO.matcher(codigo).matches()) {
            throw new ValidacionException("El código debe tener el formato SM-0000, por ejemplo SM-0001.");
        }
        return codigo;
    }

    public static int pares(String valor) {
        String texto = Objects.toString(valor, "").trim();
        if (NUMERO_DE_PARES.matcher(texto).matches()) {
            int cantidad = Integer.parseInt(texto);
            if (cantidad >= PARES_MINIMOS && cantidad <= PARES_MAXIMOS) {
                return cantidad;
            }
        }
        throw new ValidacionException("Los pares deben ser un número entero entre "
                + PARES_MINIMOS + " y " + PARES_MAXIMOS + ".");
    }

    public static LocalDate fechaMinima() {
        return LocalDate.now().plusDays(DIAS_ANTICIPACION);
    }

    public static LocalDate fechaEntrega(LocalDate fecha) {
        LocalDate minima = fechaMinima();
        if (fecha.isBefore(minima)) {
            throw new ValidacionException("La fecha de entrega debe ser " + minima.format(FORMATO_FECHA)
                    + " o posterior (" + DIAS_ANTICIPACION + " días de anticipación).");
        }
        return fecha;
    }
}
