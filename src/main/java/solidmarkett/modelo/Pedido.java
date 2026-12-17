package solidmarkett.modelo;

import java.time.LocalDate;

public abstract sealed class Pedido permits Personalizadas, Running, Urbanas {

    public enum Tipo {
        PERSONALIZADAS("Personalizadas"),
        RUNNING("Running"),
        URBANAS("Urbanas");

        private final String etiqueta;

        Tipo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public enum Estado {
        RECIBIDO("Recibido"),
        EN_PRODUCCION("En producción"),
        LISTO_PARA_RETIRO("Listo para retiro"),
        ENTREGADO("Entregado");

        private final String etiqueta;

        Estado(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private final String codigo;
    private final Cliente cliente;
    private final LocalDate fechaEntrega;
    private final Estado estado;

    protected Pedido(String codigo, Cliente cliente, LocalDate fechaEntrega, Estado estado) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.fechaEntrega = fechaEntrega;
        this.estado = estado;
    }

    public abstract Tipo getTipo();

    public abstract double calcularValor();

    public abstract int getPares();

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public Estado getEstado() {
        return estado;
    }
}
