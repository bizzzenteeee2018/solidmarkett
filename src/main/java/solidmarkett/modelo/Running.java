package solidmarkett.modelo;

import java.time.LocalDate;

public final class Running extends Pedido implements Recargable {

    private static final double PRECIO_POR_PAR = 60_000;

    public enum Amortiguacion {
        BAJA("Baja", 0),
        MEDIA("Media", 6_000),
        ALTA("Alta", 12_000);

        private final String etiqueta;
        private final int recargoPorPar;

        Amortiguacion(String etiqueta, int recargoPorPar) {
            this.etiqueta = etiqueta;
            this.recargoPorPar = recargoPorPar;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private final int pares;
    private final Amortiguacion amortiguacion;

    public Running(String codigo, Cliente cliente, LocalDate fechaEntrega, Estado estado,
                   int pares, Amortiguacion amortiguacion) {
        super(codigo, cliente, fechaEntrega, estado);
        this.pares = pares;
        this.amortiguacion = amortiguacion;
    }

    @Override
    public Tipo getTipo() {
        return Tipo.RUNNING;
    }

    @Override
    public double costoRecargo() {
        return pares * amortiguacion.recargoPorPar;
    }

    @Override
    public double calcularValor() {
        return pares * PRECIO_POR_PAR + costoRecargo();
    }

    public int getPares() {
        return pares;
    }

    public Amortiguacion getAmortiguacion() {
        return amortiguacion;
    }
}
