package u4.tapproyecto2026;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import u4.tapproyecto2026.model.Producto;

public class MielController {

    @FXML
    private TextField idTextField, txtNombre, txtPrecio, txtStock;
    @FXML
    private ComboBox<String> cmbCategoria; // Cambiado <?> por <String>

    @FXML
    private Button btnInsertar, btnModificar, btnEliminar;
    @FXML
    private MenuItem exportPdfItem, salirMenuItem;

    @FXML
    private Menu archivoMenu;

    @FXML
    private Menu aboutMenu;

    @FXML
    private Menu ventasMenu;

    @FXML
    private Label catLabel;

    @FXML
    private TableView<Producto> tablaProductos;
    @FXML
    private TableColumn<Producto, Integer> colID;
    @FXML
    private TableColumn<Producto, String> colNombre;
    @FXML
    private TableColumn<Producto, String> colCategoria;
    @FXML
    private TableColumn<Producto, Double> colPrecio;
    @FXML
    private TableColumn<Producto, Integer> colStock;

    @FXML
    private Label labelNombre;

    @FXML
    private Label labelPrecio;

    @FXML
    private Label labelStock;

    @FXML
    private Label label_titleGestion;

    @FXML
    private BorderPane mainPanel;

    @FXML
    private MenuBar menuBar;

    @FXML
    private Menu menuReportes;

    @FXML
    private VBox vboxProductos;

    private ObservableList<Producto> listaMiel = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // El nombre entre comillas debe ser el nombre del ATRIBUTO en tu clase Producto.java
        colID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        // Cargar los datos al abrir el programa
        consultarBaseDatos();

        // Configurar el combo de categorías
        cmbCategoria.setItems(FXCollections.observableArrayList("Miel de Azahar", "Miel de Mezquite", "Propóleo", "Polen", "Jalea Real"));
    }

    // --- Métodos de Acción (Eventos de los botones) ---

    @FXML
    private void onInsertarClick() {
        // 1. Validar que los campos no estén vacíos antes de intentar nada
        if (txtNombre.getText().isEmpty() || txtPrecio.getText().isEmpty() ||
                txtStock.getText().isEmpty() || cmbCategoria.getValue() == null) {
            System.out.println("Error: Todos los campos son obligatorios.");
            return;
        }

        Connection conexion = null;
        Statement instruccion = null;

        try {
            // 2. Obtener y convertir datos
            String nombre = txtNombre.getText();
            String categoria = cmbCategoria.getValue();
            double precio = Double.parseDouble(txtPrecio.getText());
            int stock = Integer.parseInt(txtStock.getText());

            // 3. Conectar y ejecutar
            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection("jdbc:mysql://localhost/miel", "root", "apples_123");

            String sql = "INSERT INTO productos (nombre, categoria, precio, stock) VALUES ("
                    + "'" + nombre + "', "
                    + "'" + categoria + "', "
                    + precio + ", "
                    + stock + ")";

            instruccion = conexion.createStatement();
            instruccion.execute(sql);

            System.out.println("Producto guardado con éxito");

            // 4. Limpiar campos y refrescar la tabla
            txtNombre.clear();
            txtPrecio.clear();
            txtStock.clear();
            consultarBaseDatos();

        } catch (NumberFormatException e) {
            System.out.println("Error: Ingresa solo números válidos en Precio y Stock.");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (instruccion != null) instruccion.close();
                if (conexion != null) conexion.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    public void consultarBaseDatos() {
        // 1. Limpiar la lista para evitar duplicados
        listaMiel.clear();

        String sql = "SELECT * FROM productos"; // Revisa que el nombre de tu tabla sea correcto

        try (Connection conexion = DriverManager.getConnection("jdbc:mysql://localhost/miel", "root", "apples_123");
             Statement instruccion = conexion.createStatement();
             ResultSet resultado = instruccion.executeQuery(sql)) {

            while (resultado.next()) {
                // 2. Crear el objeto Producto con los datos de la fila actual
                // IMPORTANTE: Los nombres entre comillas deben ser los de las COLUMNAS en MySQL
                Producto p = new Producto(
                        resultado.getInt("id_productos"),
                        resultado.getString("nombre"),
                        resultado.getString("categoria"),
                        resultado.getDouble("precio"),
                        resultado.getInt("stock")
                );
                listaMiel.add(p);
            }

            // 3. Vincular la lista a la tabla
            tablaProductos.setItems(listaMiel);

        } catch (SQLException e) {
            System.out.println("Error al consultar: " + e.getMessage());
        }
    }

    @FXML
    private void onModificarClick() {
        Connection conexion = null;
        Statement instruccion = null;

        try {
            // 1. Obtener datos de la GUI
            String idTexto = idTextField.getText();

            if (idTexto.isEmpty() || idTexto.equals("ID")) {
                System.out.println("Error: Primero selecciona un producto de la tabla.");
                return; // Detiene la ejecución para que no truene
            }

            int id = Integer.parseInt(idTexto);

            String nombre = txtNombre.getText();
            String categoria = cmbCategoria.getValue();
            double precio = Double.parseDouble(txtPrecio.getText());
            int stock = Integer.parseInt(txtStock.getText());

            // 2. Conectar (Usa tus credenciales)
            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection("jdbc:mysql://localhost/miel", "root", "apples_123");

            // 3. Crear SQL de actualización
            String sql = "UPDATE productos SET "
                    + "nombre = '" + nombre + "', "
                    + "categoria = '" + categoria + "', "
                    + "precio = " + precio + ", "
                    + "stock = " + stock + " "
                    + "WHERE id_productos = " + id;

            instruccion = conexion.createStatement();
            int filasAfectadas = instruccion.executeUpdate(sql);

            if (filasAfectadas > 0) {
                System.out.println("Producto actualizado correctamente");
                consultarBaseDatos(); // Refresca la tabla para ver los cambios
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (instruccion != null) instruccion.close();
                if (conexion != null) conexion.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    @FXML
    private void onEliminarClick() {
        Connection conexion = null;
        Statement instruccion = null;

        try {
            String idTexto = idTextField.getText();

            if (idTexto.isEmpty() || idTexto.equals("ID")) {
                System.out.println("Error: Primero selecciona un producto de la tabla.");
                return;
            }

            int id = Integer.parseInt(idTexto);

            Class.forName("com.mysql.cj.jdbc.Driver");
            conexion = DriverManager.getConnection("jdbc:mysql://localhost/miel", "root", "apples_123");

            // SQL para borrar
            String sql = "DELETE FROM productos WHERE id_productos = " + id;

            instruccion = conexion.createStatement();
            instruccion.executeUpdate(sql);

            System.out.println("Producto eliminado");

            // Limpiar campos y refrescar tabla
            txtNombre.clear();
            txtPrecio.clear();
            txtStock.clear();
            idTextField.clear();
            consultarBaseDatos();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (instruccion != null) instruccion.close();
                if (conexion != null) conexion.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    @FXML
    private void onTableClick() {
        Producto p = tablaProductos.getSelectionModel().getSelectedItem();
        if (p != null) {
            idTextField.setText(String.valueOf(p.getId()));
            txtNombre.setText(p.getNombre());
            txtPrecio.setText(String.valueOf(p.getPrecio()));
            txtStock.setText(String.valueOf(p.getStock()));
            cmbCategoria.setValue(p.getCategoria());
        }
    }

    @FXML
    private void onSalirClick() {
        System.exit(0);
    }

    @FXML
    private void onExportarPdfClick() {
        String destino = "Reporte_Miel.pdf";
        try {
            PdfWriter writer = new PdfWriter(destino);
            PdfDocument pdf = new PdfDocument(writer);
            Document documento = new Document(pdf);

            // Título con la sintaxis correcta de iText 7
            documento.add(new Paragraph("Reporte de Inventario - Miel y Derivados")
                    .setBold()
                    .setFontSize(18));

            documento.add(new Paragraph("Fecha: " + java.time.LocalDate.now()));
            documento.add(new Paragraph("\n"));

            // Tabla configurada al 100% del ancho del PDF
            Table tabla = new Table(UnitValue.createPercentArray(new float[]{10, 30, 25, 15, 20}));
            tabla.setWidth(UnitValue.createPercentValue(100));

            // Cabeceras con estilo
            tabla.addHeaderCell(new Paragraph("ID").setBold());
            tabla.addHeaderCell(new Paragraph("Nombre").setBold());
            tabla.addHeaderCell(new Paragraph("Categoría").setBold());
            tabla.addHeaderCell(new Paragraph("Precio").setBold());
            tabla.addHeaderCell(new Paragraph("Stock").setBold());

            // Datos
            for (Producto p : listaMiel) {
                tabla.addCell(String.valueOf(p.getId()));
                tabla.addCell(p.getNombre());
                tabla.addCell(p.getCategoria());
                tabla.addCell("$" + p.getPrecio());
                tabla.addCell(String.valueOf(p.getStock()));
            }

            documento.add(tabla);
            documento.close();

            // Alerta de éxito
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setContentText("¡Reporte generado! Lo puedes encontrar en la carpeta de tu proyecto.");
            alert.showAndWait();

        } catch (Exception e) {
        }
    }

    @FXML
    private void onAboutClick() {

    }

    @FXML
    private void onClickVentas(){

    }
}