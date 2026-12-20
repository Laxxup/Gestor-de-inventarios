package u4.tapproyecto2026;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import u4.tapproyecto2026.model.Producto;
import u4.tapproyecto2026.model.VentaTabla;
import u4.tapproyecto2026.service.ExcelService;
import u4.tapproyecto2026.service.PdfService;
import u4.tapproyecto2026.service.ProductoService;
import u4.tapproyecto2026.service.VentaService;
import u4.tapproyecto2026.util.WindowManager;

public class VentaController {

    private final ObservableList<VentaTabla> listaVentas = FXCollections.observableArrayList();
    private final ProductoService productoService = new ProductoService();
    private final VentaService ventaService = new VentaService();
    private final PdfService pdfService = new PdfService();
    private final ExcelService excelService = new ExcelService();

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
    private ComboBox<Producto> cbProductos;

    @FXML
    private TableView<VentaTabla> tablaVentas;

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
        alert.setContentText("Sistema de Gestión para Inventario y Ventas de Productos Apícolas");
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
            mostrarVentas();
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo eliminar la venta.");
        }
    }

    @FXML
    void onClickExportarPdf(ActionEvent event) {
        try {
            String archivo = pdfService.generarReporteVentas(listaVentas);
            mostrarAlerta("Éxito", "El reporte PDF de ventas ha sido generado correctamente:\n" + archivo);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo generar el reporte.");
        }
    }

    @FXML
    void onClickExportarExcel(ActionEvent event) {
        try {
            String archivo = excelService.exportarVentas(listaVentas);
            mostrarAlerta("Éxito", "El reporte Excel de ventas ha sido generado correctamente:\n" + archivo);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo generar el reporte.");
        }
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    @FXML
    void onClickLimpiar(ActionEvent event) {
        idField.clear();
        cantidadField.clear();
        cbProductos.getSelectionModel().clearSelection();

        labelStock.setText("Stock: 0");
        labelPu.setText("Precio Unit.: $0.00");
        labelTotal.setText("TOTAL: $0.00");

        cbProductos.requestFocus();
    }

    @FXML
    void onClickRegistrar(ActionEvent event) {
        Producto productoSeleccionado = cbProductos.getSelectionModel().getSelectedItem();
        String cantidadTexto = cantidadField.getText();

        if (productoSeleccionado == null || cantidadTexto.isEmpty()) {
            System.out.println("Por favor, llena todos los campos.");
            return;
        }

        try {
            int cantidad = Integer.parseInt(cantidadTexto);

            if (cantidad > productoSeleccionado.getStock()) {
                System.out.println("No hay suficiente stock.");
                return;
            }

            ventaService.registrarVenta(productoSeleccionado.getId(), cantidad, productoSeleccionado.getPrecio());

            cargarProductos();
            mostrarVentas();
            onClickLimpiar(null);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void onClickSalir(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Salir");
        alert.setHeaderText("¿Estás seguro de que deseas salir?");
        alert.setContentText("Cualquier dato no registrado se perderá.");

        if (alert.showAndWait().filter(btn -> btn == ButtonType.OK).isPresent()) {
            Stage stage = (Stage) mainPanel.getScene().getWindow();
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
        idVentasCol.setCellValueFactory(new PropertyValueFactory<>("idVenta"));
        productoCol.setCellValueFactory(new PropertyValueFactory<>("nombreProducto"));
        cantidadCol.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        puCol.setCellValueFactory(new PropertyValueFactory<>("precioUnitario"));
        subTotalCol.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        fechaCol.setCellValueFactory(new PropertyValueFactory<>("fecha"));

        tablaVentas.setItems(listaVentas);
        tablaVentas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        cbProductos.setConverter(new StringConverter<>() {
            @Override
            public String toString(Producto p) {
                return p == null ? "" : p.getNombre();
            }

            @Override
            public Producto fromString(String s) {
                return null;
            }
        });

        cargarProductos();
        mostrarVentas();

        cantidadField.textProperty().addListener((obs, oldVal, newVal) -> {
            Producto seleccion = cbProductos.getSelectionModel().getSelectedItem();
            if (seleccion != null) {
                actualizarLabels(seleccion);
            }
        });

        cbProductos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                actualizarLabels(newVal);
            }
        });
    }

    private void cargarProductos() {
        cbProductos.setItems(FXCollections.observableArrayList(productoService.listar()));
    }

    private void actualizarLabels(Producto producto) {
        if (producto != null) {
            labelStock.setText("Stock: " + producto.getStock());
            labelPu.setText(String.format("Precio Unit.: $%.2f", producto.getPrecio()));
            calcularTotal(producto.getPrecio());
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
    }
}
