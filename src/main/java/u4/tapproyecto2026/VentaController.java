package u4.tapproyecto2026;

import javafx.event.ActionEvent;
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
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import u4.tapproyecto2026.model.VentaTabla;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class VentaController {

    // Clase auxiliar para guardar datos del producto en memoria
    class DatosProducto {
        int id;
        int stock;
        double precio;
        DatosProducto(int id, int stock, double precio) {
            this.id = id;
            this.stock = stock;
            this.precio = precio;
        }
    }

    // Esta lista guardará los objetos de tipo VentaTabla que se mostrarán en la tabla
    private javafx.collections.ObservableList<VentaTabla> listaVentas = javafx.collections.FXCollections.observableArrayList();

    private java.sql.Connection conexion;
    private java.util.Map<String, DatosProducto> mapaProductos = new java.util.HashMap<>();

    @FXML
    private Menu aboutMenu;

    @FXML
    private MenuItem aboutMenuItem;

    @FXML
    private Menu archivoMenu;

    @FXML
    private TextField cantidadField;

    @FXML
    private Button eliminarBoton;

    @FXML
    private MenuItem exportPdfMenuItem;

    @FXML
    private ComboBox<String> cbProductos; // Para los nombres de la miel

    @FXML
    private TableView<VentaTabla> tablaVentas; // Tu nueva clase de modelo

    @FXML
    private TableColumn<VentaTabla, Integer> idVentasCol;
    @FXML
    private TableColumn<VentaTabla, String> productoCol;
    @FXML
    private TableColumn<VentaTabla, Integer> cantidadCol;
    @FXML
    private TableColumn<VentaTabla, Double> puCol;
    @FXML
    private TableColumn<VentaTabla, Double> subTotalCol;
    @FXML
    private TableColumn<VentaTabla, String> fechaCol;

    @FXML
    private MenuItem goToInventarioMenuItem;

    @FXML
    private TextField idField;

    @FXML
    private Label labelCantidad;

    @FXML
    private Label labelProducto;

    @FXML
    private Label labelPu;

    @FXML
    private Label labelStock;

    @FXML
    private Label labelTotal;

    @FXML
    private Label labelVentas;

    @FXML
    private Button limpiarBoton;

    @FXML
    private BorderPane mainPanel;

    @FXML
    private MenuBar menuBar;

    @FXML
    private Menu menuInventario;

    @FXML
    private Button registrarBoton;

    @FXML
    private Menu reportesMenu;

    @FXML
    private MenuItem salirMenuItem;

    @FXML
    private VBox vboxVentas;

    @FXML
    void onClickAbout(ActionEvent event) {

    }

    @FXML
    void onClickEliminar(ActionEvent event) {

    }

    @FXML
    void onClickExportarPdf(ActionEvent event) {
        String nombreArchivo = "Reporte_Ventas_Miel.pdf";
        try {
            // 1. Configuración del escritor y documento
            com.itextpdf.kernel.pdf.PdfWriter writer = new com.itextpdf.kernel.pdf.PdfWriter(nombreArchivo);
            com.itextpdf.kernel.pdf.PdfDocument pdf = new com.itextpdf.kernel.pdf.PdfDocument(writer);
            com.itextpdf.layout.Document documento = new com.itextpdf.layout.Document(pdf);

            // 2. Título del reporte
            documento.add(new com.itextpdf.layout.element.Paragraph("REPORTE DE VENTAS - MIEL Y DERIVADOS")
                    .setBold().setFontSize(18).setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER));
            documento.add(new com.itextpdf.layout.element.Paragraph("Generado el: " + java.time.LocalDateTime.now())
                    .setItalic().setFontSize(10));
            documento.add(new com.itextpdf.layout.element.Paragraph("\n"));

            // 3. Crear la tabla del PDF (6 columnas igual que tu TableView)
            float[] anchosColumnas = {50f, 150f, 70f, 80f, 80f, 100f};
            com.itextpdf.layout.element.Table tablaPdf = new com.itextpdf.layout.element.Table(anchosColumnas);

            // Encabezados
            tablaPdf.addCell("Folio");
            tablaPdf.addCell("Producto");
            tablaPdf.addCell("Cant.");
            tablaPdf.addCell("Precio U.");
            tablaPdf.addCell("Subtotal");
            tablaPdf.addCell("Fecha");

            // 4. Llenar la tabla con los datos de la ObservableList
            double granTotal = 0;
            for (VentaTabla venta : listaVentas) {
                tablaPdf.addCell(String.valueOf(venta.getIdVenta()));
                tablaPdf.addCell(venta.getNombreProducto());
                tablaPdf.addCell(String.valueOf(venta.getCantidad()));
                tablaPdf.addCell(String.format("$%.2f", venta.getPrecioUnitario()));
                tablaPdf.addCell(String.format("$%.2f", venta.getSubtotal()));
                tablaPdf.addCell(venta.getFecha());
                granTotal += venta.getSubtotal();
            }

            documento.add(tablaPdf);

            // 5. Agregar el Gran Total al final
            documento.add(new com.itextpdf.layout.element.Paragraph("\nTOTAL ACUMULADO: $" + String.format("%.2f", granTotal))
                    .setBold().setTextAlignment(com.itextpdf.layout.properties.TextAlignment.RIGHT));

            documento.close();
            System.out.println("Reporte de ventas generado con éxito.");

            // Opcional: Alerta de éxito
            mostrarAlerta("Éxito", "El reporte de ventas ha sido generado como: " + nombreArchivo);

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo generar el reporte.");
        }
    }

    // Método auxiliar para alertas
    private void mostrarAlerta(String titulo, String contenido) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    @FXML
    void onClickLimpiar(ActionEvent event) {
        // 1. Limpiar los campos de entrada
        idField.clear(); // Aunque es autoincrementable, es bueno asegurar que esté vacío
        cantidadField.clear();

        // 2. Resetear el ComboBox
        cbProductos.getSelectionModel().clearSelection();

        // 3. Restaurar los Labels a su estado inicial
        labelStock.setText("Stock: 0");
        labelPu.setText("Precio Unit.: $0.00");
        labelTotal.setText("TOTAL: $0.00");

        // 4. (Opcional) Poner el foco en el ComboBox para la siguiente venta
        cbProductos.requestFocus();
    }

    @FXML
    void onClickRegistrar(ActionEvent event) {
        String productoSeleccionado = cbProductos.getSelectionModel().getSelectedItem();
        String cantidadTexto = cantidadField.getText();

        if (productoSeleccionado == null || cantidadTexto.isEmpty()) {
            System.out.println("Por favor, llena todos los campos.");
            return;
        }

        try {
            int cantidadAVender = Integer.parseInt(cantidadTexto);
            DatosProducto datos = mapaProductos.get(productoSeleccionado);

            // Validar stock antes de intentar la venta
            if (cantidadAVender > datos.stock) {
                System.out.println("No hay suficiente stock disponible.");
                return;
            }

            // --- INICIO DE TRANSACCIÓN ---
            conexion.setAutoCommit(false);

            // 1. Insertar en la tabla 'ventas' (para obtener el ID de venta y fecha)
            double totalVenta = cantidadAVender * datos.precio;
            String sqlVenta = "INSERT INTO ventas (total, fecha) VALUES (?, NOW())";
            PreparedStatement psVenta = conexion.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            psVenta.setDouble(1, totalVenta);
            psVenta.executeUpdate();

            // Obtener el ID que MySQL acaba de generar para esta venta
            ResultSet rsKeys = psVenta.getGeneratedKeys();
            rsKeys.next();
            int idGenerado = rsKeys.getInt(1);

            // 2. Insertar en 'detalle_ventas'
            String sqlDetalle = "INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, subtotal) VALUES (?, ?, ?, ?)";
            PreparedStatement psDetalle = conexion.prepareStatement(sqlDetalle);
            psDetalle.setInt(1, idGenerado);
            psDetalle.setInt(2, datos.id);
            psDetalle.setInt(3, cantidadAVender);
            psDetalle.setDouble(4, totalVenta);
            psDetalle.executeUpdate();

            // 3. DESCONTAR STOCK en la tabla 'productos'
            String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id_productos = ?";
            PreparedStatement psStock = conexion.prepareStatement(sqlStock);
            psStock.setInt(1, cantidadAVender);
            psStock.setInt(2, datos.id);
            psStock.executeUpdate();

            // --- FINALIZAR TRANSACCIÓN ---
            conexion.commit();
            conexion.setAutoCommit(true);

            System.out.println("Venta registrada con éxito.");

            // Actualizar la interfaz
            cargarProductos(); // Para refrescar los stocks en el mapa y combo
            mostrarVentas();   // Para ver la nueva venta en la tabla
            onClickLimpiar(null); // Limpiar los campos

        } catch (Exception e) {
            try { conexion.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
        }
    }

    @FXML
    void onClickSalir(ActionEvent event) {
        // 1. Obtenemos la "escena" actual a través de cualquier componente (por ejemplo, el botón)
        // 2. Obtenemos el "Stage" (la ventana) y la cerramos.
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Salir");
        alert.setHeaderText("¿Estás seguro de que deseas salir?");
        alert.setContentText("Cualquier dato no registrado se perderá.");

        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            javafx.stage.Stage stage = (javafx.stage.Stage) registrarBoton.getScene().getWindow();
            stage.close();
        }
    }

    @FXML
    void onClickgotoInventario(ActionEvent event) {
        try {
            // 1. Cargar la vista del inventario (ajusta el nombre del archivo fxml)
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("miel-view.fxml"));
            javafx.scene.Parent root = loader.load();

            // 2. Crear la nueva escena y mostrarla
            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Inventario - Miel y Derivados");
            stage.setScene(new javafx.scene.Scene(root));
            stage.show();

            // 3. Cerrar la ventana actual de Ventas
            javafx.stage.Stage currentStage = (javafx.stage.Stage) registrarBoton.getScene().getWindow();
            currentStage.close();

        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void initialize() {
        // 1. Configurar columnas (usa los nombres de los getters en VentaTabla)
        idVentasCol.setCellValueFactory(new PropertyValueFactory<>("idVenta"));
        productoCol.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        cantidadCol.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        puCol.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        subTotalCol.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        fechaCol.setCellValueFactory(new PropertyValueFactory<>("fecha"));

        // 2. Conectar y cargar
        conexion = Conexion.getConnection();

        cargarProductos();
        mostrarVentas();

        cantidadField.textProperty().addListener((obs, oldVal, newVal) -> {
            String seleccion = (String) cbProductos.getSelectionModel().getSelectedItem();
            if (seleccion != null) {
                actualizarLabels(seleccion);
            }
        });

        // 3. Listener para el ComboBox
        cbProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                actualizarLabels(newVal);
            }
        });
    }

    private void cargarProductos() {
        cbProductos.getItems().clear();
        mapaProductos.clear();
        String sql = "SELECT id_productos, nombre, stock, precio FROM productos";

        try (java.sql.Statement st = conexion.createStatement();
             java.sql.ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                String nombre = rs.getString("nombre");
                int id = rs.getInt("id_productos");
                int stock = rs.getInt("stock");
                double precio = rs.getDouble("precio");

                cbProductos.getItems().add(nombre);
                mapaProductos.put(nombre, new DatosProducto(id, stock, precio));
            }
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
    }

    private void actualizarLabels(String nombreProducto) {
        DatosProducto datos = mapaProductos.get(nombreProducto);
        if (datos != null) {
            labelStock.setText("Stock: " + datos.stock);
            labelPu.setText(String.format("Precio Unit.: $%.2f", datos.precio));

            // Si ya hay una cantidad escrita, calculamos el total de una vez
            calcularTotal(datos.precio);
        }
    }

    private void calcularTotal(double precio) {
        try {
            if (!cantidadField.getText().isEmpty()) {
                int cant = Integer.parseInt(cantidadField.getText());
                labelTotal.setText(String.format("TOTAL: $%.2f", cant * precio));
            } else {
                labelTotal.setText("TOTAL: $0.00");
            }
        } catch (NumberFormatException e) {
            labelTotal.setText("TOTAL: Error");
        }
    }

    private void mostrarVentas() {
        listaVentas.clear(); // ObservableList<VentaTabla> que definimos antes

        // Consulta con JOIN para traer nombres de productos y fechas
        String sql = "SELECT dv.id_venta, p.nombre, dv.cantidad, p.precio, dv.subtotal, v.fecha " +
                "FROM detalle_ventas dv " +
                "JOIN productos p ON dv.id_producto = p.id_productos " +
                "JOIN ventas v ON dv.id_venta = v.id_venta " +
                "ORDER BY v.fecha DESC"; // Las más recientes primero

        try (Statement st = conexion.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                listaVentas.add(new VentaTabla(
                        rs.getInt("id_venta"),
                        rs.getString("nombre"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio"),
                        rs.getDouble("subtotal"),
                        rs.getString("fecha")
                ));
            }
            tablaVentas.setItems(listaVentas);
        } catch (SQLException e) {
            System.err.println("Error al mostrar ventas: " + e.getMessage());
        }
    }
}
