package solidmarkett.modelo;

public record Cliente(int id, String nombre, String telefono) {

    @Override
    public String toString() {
        return nombre;
    }
}
