package u4.tapproyecto2026;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.stage.*;
import u4.tapproyecto2026.model.Producto;
import u4.tapproyecto2026.service.ExcelService;
import u4.tapproyecto2026.service.PdfService;
import u4.tapproyecto2026.service.ProductoService;
import u4.tapproyecto2026.util.WindowManager;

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

    // ************* //

    private ProductoService service = new ProductoService();

    public void cargarTabla() {
        listaMiel.setAll(service.listar());
    }

    @FXML
    public void initialize() {
        colID.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        tablaProductos.setItems(listaMiel);

        cmbCategoria.setItems(FXCollections.observableArrayList(
                "Miel de Azahar", "Miel de Mezquite", "Propóleo", "Polen", "Jalea Real"
        ));

        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        cargarTabla();
    }

    // --- Métodos de Acción (Eventos de los botones) ---

    @FXML
    private void onInsertarClick() {
        try {
            service.insertar(
                    txtNombre.getText(),
                    cmbCategoria.getValue(),
                    Double.parseDouble(txtPrecio.getText()),
                    Integer.parseInt(txtStock.getText())
            );

            limpiarCampos();
            cargarTabla();

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onModificarClick() {
        try {
            int id = Integer.parseInt(idTextField.getText());

            service.actualizar(
                    id,
                    txtNombre.getText(),
                    cmbCategoria.getValue(),
                    Double.parseDouble(txtPrecio.getText()),
                    Integer.parseInt(txtStock.getText())
            );

            cargarTabla();

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminarClick() {
        try {
            int id = Integer.parseInt(idTextField.getText());
            service.eliminar(id);

            limpiarCampos();
            cargarTabla();

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtPrecio.clear();
        txtStock.clear();
        idTextField.clear();
    }

    private void mostrarError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(msg);
        alert.showAndWait();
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
        // 1. Obtenemos la "escena" actual a través de cualquier componente (por ejemplo, el botón)
        // 2. Obtenemos el "Stage" (la ventana) y la cerramos.
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION);
        alert.setTitle("Salir");
        alert.setHeaderText("¿Estás seguro de que deseas salir?");
        alert.setContentText("Cualquier dato no registrado se perderá.");

        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            javafx.stage.Stage stage = (javafx.stage.Stage) mainPanel.getScene().getWindow();
            stage.close();
        }
    }

    // Método auxiliar para alertas
    private void mostrarAlerta(String titulo, String contenido) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setContentText(contenido);
        alert.showAndWait();
    }

    private PdfService pdfService = new PdfService();

    @FXML
    private void onExportarPdfClick() {
        try {

            pdfService.generarReporteProductos(listaMiel);

            mostrarAlerta("Éxito", "El reporte PDF de ventas ha sido generado correctamente");

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo generar el reporte.");
        }
    }

    private ExcelService excelService = new ExcelService();

    @FXML
    private void onExportarExcelClick() {
        try {

            excelService.exportarProductos(listaMiel);

            mostrarAlerta("Éxito", "El reporte Excel de ventas ha sido generado correctamente");

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo generar el reporte.");
        }
    }

    @FXML
    private void onClickAboutUs() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("Miel del Campo es una empresa distribuidora de miel y productos 100% naturales. Siempre a tu disposición.");
        alert.showAndWait();
    }

    @FXML
    private void onClickGotoVentas() {

        try {

            WindowManager.switchWindow(
                    mainPanel,
                    "ventas-view.fxml",
                    "Ventas"
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}