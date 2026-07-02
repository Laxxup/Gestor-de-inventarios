package u4.tapproyecto2026.service;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import u4.tapproyecto2026.model.VentaTabla;
import u4.tapproyecto2026.util.Conexion;

import java.sql.*;
import java.util.*;

public class VentaService {

    public List<VentaTabla> listarVentas() {
        List<VentaTabla> lista = new ArrayList<>();

        String sql = "SELECT dv.id_venta, p.nombre, dv.cantidad, p.precio, dv.subtotal, v.fecha " +
                "FROM detalle_ventas dv " +
                "JOIN productos p ON dv.id_producto = p.id_productos " +
                "JOIN ventas v ON dv.id_venta = v.id_venta " +
                "ORDER BY v.fecha DESC";

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new VentaTabla(
                        rs.getInt("id_venta"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio"),
                        rs.getDouble("subtotal"),
                        rs.getString("fecha")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public void registrarVenta(int idProducto, int cantidad, double precio) throws SQLException {

        Connection con = null;

        try {
            con = Conexion.getConnection();
            con.setAutoCommit(false);

            double total = cantidad * precio;

            String sqlVenta = "INSERT INTO ventas (total, fecha) VALUES (?, NOW())";
            PreparedStatement psVenta = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            psVenta.setDouble(1, total);
            psVenta.executeUpdate();

            ResultSet rs = psVenta.getGeneratedKeys();
            rs.next();
            int idVenta = rs.getInt(1);

            String sqlDetalle = "INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)";
            PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
            psDetalle.setInt(1, idVenta);
            psDetalle.setInt(2, idProducto);
            psDetalle.setInt(3, cantidad);
            psDetalle.setDouble(4, total);
            psDetalle.executeUpdate();

            String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id_productos = ?";
            PreparedStatement psStock = con.prepareStatement(sqlStock);
            psStock.setInt(1, cantidad);
            psStock.setInt(2, idProducto);
            psStock.executeUpdate();

            con.commit();

        } catch (Exception e) {
            if (con != null) con.rollback();
            throw new SQLException("Error al registrar venta", e);
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (Exception ignored) {}
            }
        }
    }

    public void eliminarVenta(int idVenta) throws SQLException {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Eliminar venta?");
        alert.setContentText("Esta acción no se puede deshacer.");

        if (alert.showAndWait().get() == ButtonType.OK) {

            Connection con = Conexion.getConnection();

            try {

                con.setAutoCommit(false);

                // 1. eliminar detalle
                String sqlDetalle = "DELETE FROM detalle_ventas WHERE id_venta = ?";
                PreparedStatement ps1 = con.prepareStatement(sqlDetalle);
                ps1.setInt(1, idVenta);
                ps1.executeUpdate();

                // 2. eliminar venta
                String sqlVenta = "DELETE FROM ventas WHERE id_venta = ?";
                PreparedStatement ps2 = con.prepareStatement(sqlVenta);
                ps2.setInt(1, idVenta);
                ps2.executeUpdate();

                con.commit();

            } catch (Exception e) {

                con.rollback();
                throw e;

            } finally {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }
}