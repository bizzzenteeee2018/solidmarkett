package solidmarkett.datos;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import solidmarkett.modelo.Cliente;
import solidmarkett.modelo.Pedido;
import solidmarkett.modelo.Personalizadas;
import solidmarkett.modelo.Running;
import solidmarkett.modelo.Urbanas;

public final class PedidoDAO {

    private static final String SELECCION = """
            SELECT p.codigo, p.tipo, p.fecha_entrega, p.estado,
                   c.id_cliente, c.nombre, c.telefono,
                   COALESCE(pe.pares, pr.pares, pu.pares) AS pares,
                   pe.con_diseno, pr.amortiguacion, pu.modelo
            FROM pedido p
            JOIN cliente c ON c.id_cliente = p.id_cliente
            LEFT JOIN pedido_personalizadas pe ON pe.codigo = p.codigo
            LEFT JOIN pedido_running pr ON pr.codigo = p.codigo
            LEFT JOIN pedido_urbanas pu ON pu.codigo = p.codigo
            """;
    private static final String[] TABLAS_DETALLE = {"pedido_personalizadas", "pedido_running", "pedido_urbanas"};

    private PedidoDAO() {
    }

    public static List<Pedido> buscar(String texto, Pedido.Tipo tipo) throws SQLException {
        String patron = "%" + texto.trim() + "%";
        String nombreTipo = tipo == null ? null : tipo.name();
        List<Pedido> pedidos = new ArrayList<>();
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement(SELECCION
                     + "WHERE (p.codigo LIKE ? OR c.nombre LIKE ?) AND (? IS NULL OR p.tipo = ?) ORDER BY p.codigo")) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, nombreTipo);
            ps.setString(4, nombreTipo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pedidos.add(mapear(rs));
                }
            }
        }
        return pedidos;
    }

    public static boolean existe(String codigo) throws SQLException {
        try (Connection con = Conexion.abrir();
             PreparedStatement ps = con.prepareStatement("SELECT 1 FROM pedido WHERE codigo = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void guardar(Pedido pedido) throws SQLException {
        try (Connection con = Conexion.abrir()) {
            con.setAutoCommit(false);
            try {
                ejecutar(con, """
                        INSERT INTO pedido (codigo, id_cliente, tipo, fecha_entrega, estado)
                        VALUES (?, ?, ?, ?, ?)
                        ON DUPLICATE KEY UPDATE id_cliente = VALUES(id_cliente), tipo = VALUES(tipo),
                                                fecha_entrega = VALUES(fecha_entrega), estado = VALUES(estado)
                        """, pedido.getCodigo(), pedido.getCliente().id(), pedido.getTipo().name(),
                        Date.valueOf(pedido.getFechaEntrega()), pedido.getEstado().name());
                for (String tabla : TABLAS_DETALLE) {
                    ejecutar(con, "DELETE FROM " + tabla + " WHERE codigo = ?", pedido.getCodigo());
                }
                insertarDetalle(con, pedido);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public static void eliminar(String codigo) throws SQLException {
        try (Connection con = Conexion.abrir()) {
            ejecutar(con, "DELETE FROM pedido WHERE codigo = ?", codigo);
        }
    }

    private static Pedido mapear(ResultSet rs) throws SQLException {
        Cliente cliente = ClienteDAO.mapear(rs);
        String codigo = rs.getString("codigo");
        LocalDate fecha = rs.getDate("fecha_entrega").toLocalDate();
        Pedido.Estado estado = Pedido.Estado.valueOf(rs.getString("estado"));
        int pares = rs.getInt("pares");
        return switch (Pedido.Tipo.valueOf(rs.getString("tipo"))) {
            case PERSONALIZADAS -> new Personalizadas(codigo, cliente, fecha, estado, pares,
                    rs.getBoolean("con_diseno"));
            case RUNNING -> new Running(codigo, cliente, fecha, estado, pares,
                    Running.Amortiguacion.valueOf(rs.getString("amortiguacion")));
            case URBANAS -> new Urbanas(codigo, cliente, fecha, estado, pares,
                    Urbanas.Modelo.valueOf(rs.getString("modelo")));
        };
    }

    private static void insertarDetalle(Connection con, Pedido pedido) throws SQLException {
        switch (pedido) {
            case Personalizadas p -> ejecutar(con,
                    "INSERT INTO pedido_personalizadas (codigo, pares, con_diseno) VALUES (?, ?, ?)",
                    p.getCodigo(), p.getPares(), p.isConDiseno());
            case Running r -> ejecutar(con,
                    "INSERT INTO pedido_running (codigo, pares, amortiguacion) VALUES (?, ?, ?)",
                    r.getCodigo(), r.getPares(), r.getAmortiguacion().name());
            case Urbanas u -> ejecutar(con,
                    "INSERT INTO pedido_urbanas (codigo, pares, modelo) VALUES (?, ?, ?)",
                    u.getCodigo(), u.getPares(), u.getModelo().name());
        }
    }

    private static void ejecutar(Connection con, String sql, Object... valores) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < valores.length; i++) {
                ps.setObject(i + 1, valores[i]);
            }
            ps.executeUpdate();
        }
    }
}
