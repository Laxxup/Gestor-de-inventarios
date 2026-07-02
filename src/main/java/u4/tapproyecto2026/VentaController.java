package u4.tapproyecto2026;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import u4.tapproyecto2026.model.Producto;
import u4.tapproyecto2026.model.VentaTabla;
import u4.tapproyecto2026.service.ExcelService;
import u4.tapproyecto2026.service.PdfService;
import u4.tapproyecto2026.service.ProductoService;
import u4.tapproyecto2026.service.VentaService;
import u4.tapproyecto2026.util.Conexion;
import u4.tapproyecto2026.util.WindowManager;

import java.sql.*;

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
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("Miel del Campo es una empresa distribuidora de miel y productos 100% naturales. Siempre a tu disposición.");
        alert.showAndWait();
    }

    @FXML
    void onClickEliminar(ActionEvent event) {

        VentaTabla ventaSeleccionada = tablaVentas.getSelectionModel().getSelectedItem();

        if (ventaSeleccionada == null) {
            mostrarAlerta("Error", "Selecciona una venta primero.");
            return;
        }

        try {

            ventaService.eliminarVenta(ventaSeleccionada.getIdVenta());

            // mostrarAlerta("Éxito", "Venta eliminada correctamente.");

            mostrarVentas(); // refrescar tabla

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo eliminar la venta.");
        }
    }

    private PdfService pdfService = new PdfService();

    @FXML
    void onClickExportarPdf(ActionEvent event) {
        try {

            pdfService.generarReporteVentas(listaVentas);

            mostrarAlerta("Éxito", "El reporte PDF de ventas ha sido generado correctamente");

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo generar el reporte.");
        }
    }

    private ExcelService excelService = new ExcelService();

    @FXML
    void onClickExportarExcel(ActionEvent event) {
        try {

            excelService.exportarVentas(listaVentas);

            mostrarAlerta("Éxito", "El reporte Excel de ventas ha sido generado correctamente");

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
            int cantidad = Integer.parseInt(cantidadTexto);
            DatosProducto datos = mapaProductos.get(productoSeleccionado);

            if (cantidad > datos.stock) {
                System.out.println("No hay suficiente stock.");
                return;
            }

            ventaService.registrarVenta(datos.id, cantidad, datos.precio);

            // UI updates
            cargarProductos();
            mostrarVentas();
            onClickLimpiar(null);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void onClickSalir(ActionEvent event) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Salir");
        alert.setHeaderText("¿Estás seguro de que deseas salir?");
        alert.setContentText("Cualquier dato no registrado se perderá.");

        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            javafx.stage.Stage stage = (javafx.stage.Stage) mainPanel.getScene().getWindow();
            stage.close();
        }
    }

    @FXML
    private void onClickgotoInventario() {

        try {

            WindowManager.switchWindow(
                    mainPanel,
                    "vista-view.fxml",
                    "Inventario"
            );

        } catch (Exception e) {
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
        try {
            conexion = Conexion.getConnection();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        tablaVentas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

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

    private ProductoService productoService = new ProductoService();
    private VentaService ventaService = new VentaService();

    private void cargarProductos() {
        cbProductos.getItems().clear();
        mapaProductos.clear();

        for (Producto p : productoService.listar()) {
            cbProductos.getItems().add(p.getNombre());
            mapaProductos.put(p.getNombre(),
                    new DatosProducto(p.getId(), p.getStock(), p.getPrecio()));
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
        listaVentas.setAll(ventaService.listarVentas());
        tablaVentas.setItems(listaVentas);
    }
}
