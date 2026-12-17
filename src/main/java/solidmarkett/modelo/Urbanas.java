package solidmarkett.modelo;

import java.time.LocalDate;

public final class Urbanas extends Pedido {

    private static final double PRECIO_POR_PAR = 40_000;

    public enum Modelo {
        CLASICO("Clásico", 0),
        SKATE("Skate", 5_000),
        TREKKING("Trekking", 10_000);

        private final String etiqueta;
        private final int recargoPorPar;

        Modelo(String etiqueta, int recargoPorPar) {
            this.etiqueta = etiqueta;
            this.recargoPorPar = recargoPorPar;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private final int pares;
    private final Modelo modelo;

    public Urbanas(String codigo, Cliente cliente, LocalDate fechaEntrega, Estado estado,
                   int pares, Modelo modelo) {
        super(codigo, cliente, fechaEntrega, estado);
        this.pares = pares;
        this.modelo = modelo;
    }

    @Override
    public Tipo getTipo() {
        return Tipo.URBANAS;
    }

    @Override
    public double calcularValor() {
        return pares * (PRECIO_POR_PAR + modelo.recargoPorPar);
    }

    public int getPares() {
        return pares;
    }

    public Modelo getModelo() {
        return modelo;
    }
}
