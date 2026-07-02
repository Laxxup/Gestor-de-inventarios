package u4.tapproyecto2026.service;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import u4.tapproyecto2026.dao.ProductoDAO;
import u4.tapproyecto2026.model.Producto;

import java.util.List;

public class ProductoService {

    private ProductoDAO dao = new ProductoDAO();

    public List<Producto> listar() {
        return dao.obtenerTodos();
    }

    public void insertar(String nombre, String categoria, double precio, int stock) {
        if ( nombre.isEmpty()) throw new RuntimeException("Nombre vacío");
        if ( precio < 0 ) throw new RuntimeException("Precio no es válido");

        dao.insertar(new Producto(0, nombre, categoria, precio, stock));
    }

    public void actualizar(int id, String nombre, String categoria, double precio, int stock) {
        dao.actualizar(new Producto(id, nombre, categoria, precio, stock));
    }

    public void eliminar(int id) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("¿Eliminar venta?");
        alert.setContentText("Esta acción no se puede deshacer.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            dao.eliminar(id);
        }
    }
}
