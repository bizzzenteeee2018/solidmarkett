package solidmarkett.modelo;

import java.time.LocalDate;

public final class Personalizadas extends Pedido implements Recargable {

    private static final double PRECIO_POR_PAR = 45_000;
    private static final double RECARGO_POR_PAR = 8_000;

    private final int pares;
    private final boolean conDiseno;

    public Personalizadas(String codigo, Cliente cliente, LocalDate fechaEntrega, Estado estado,
                          int pares, boolean conDiseno) {
        super(codigo, cliente, fechaEntrega, estado);
        this.pares = pares;
        this.conDiseno = conDiseno;
    }

    @Override
    public Tipo getTipo() {
        return Tipo.PERSONALIZADAS;
    }

    @Override
    public double costoRecargo() {
        return conDiseno ? pares * RECARGO_POR_PAR : 0;
    }

    @Override
    public double calcularValor() {
        return pares * PRECIO_POR_PAR + costoRecargo();
    }

    public int getPares() {
        return pares;
    }

    public boolean isConDiseno() {
        return conDiseno;
    }
}
