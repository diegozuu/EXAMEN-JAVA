package vista;

import controlador.ControladorSeguros;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.Seguro;

/**
 * Controlador JavaFX para VistaPrincipal.fxml (RF2, RF3, RF4, RF5).
 */
public class VistaPrincipalController {

    private final ControladorSeguros controlador = new ControladorSeguros();
    private List<Seguro> listaCompleta = new ArrayList<>();
    private final ObservableList<Seguro> datosTabla = FXCollections.observableArrayList();

    @FXML private TextField txtBuscar;
    @FXML private TableView<Seguro> tablaPolizas;
    @FXML private TableColumn<Seguro, String> colCodigo;
    @FXML private TableColumn<Seguro, String> colTipo;
    @FXML private TableColumn<Seguro, String> colCliente;
    @FXML private TableColumn<Seguro, String> colEstado;
    @FXML private TableColumn<Seguro, String> colPrima;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoSeguro().getEtiqueta()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(
            cell.getValue().getCliente().getNombreCompleto() + " (" + cell.getValue().getCliente().getRut() + ")"
        ));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado().getEtiqueta()));
        colPrima.setCellValueFactory(cell -> new SimpleStringProperty(
            String.format("$%,.0f", cell.getValue().calcularPrimaMensual())
        ));

        tablaPolizas.setItems(datosTabla);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());

        recargarTablaDesdeBD();
    }

    private void recargarTablaDesdeBD() {
        listaCompleta = controlador.listarPolizas();
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        datosTabla.clear();
        for (Seguro s : listaCompleta) {
            boolean coincide = texto.isEmpty()
                    || s.getCodigo().toLowerCase().contains(texto)
                    || s.getCliente().getRut().toLowerCase().contains(texto)
                    || s.getCliente().getNombreCompleto().toLowerCase().contains(texto);
            if (coincide) {
                datosTabla.add(s);
            }
        }
    }

    @FXML
    private void onAgregar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/AgregarSeguro.fxml"));
            Parent root = loader.load();
            AgregarSeguroController ctrl = loader.getController();
            ctrl.setControlador(controlador);

            Stage stage = new Stage();
            stage.setTitle("Agregar Seguro");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaPolizas.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (ctrl.isGuardadoExitoso()) {
                recargarTablaDesdeBD();
            }
        } catch (IOException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista Agregar Seguro:\n" + ex.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        Seguro seleccionada = tablaPolizas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un registro de la tabla para actualizar.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/ActualizarSeguro.fxml"));
            Parent root = loader.load();
            ActualizarSeguroController ctrl = loader.getController();
            ctrl.inicializarEdicion(controlador, seleccionada);

            Stage stage = new Stage();
            stage.setTitle("Actualizar Seguro");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaPolizas.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (ctrl.isGuardadoExitoso()) {
                recargarTablaDesdeBD();
            }
        } catch (IOException ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir la vista Actualizar Seguro:\n" + ex.getMessage());
        }
    }

    @FXML
    private void onBorrar() {
        Seguro seleccionada = tablaPolizas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un registro de la tabla para borrar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText(null);
        confirm.setContentText(
            "¿Está seguro de eliminar el seguro " + seleccionada.getCodigo() +
            "\nperteneciente a " + seleccionada.getCliente().getNombreCompleto() + "?"
        );

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                controlador.eliminarPoliza(seleccionada);
                recargarTablaDesdeBD();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Información", "Registro eliminado correctamente.");
            } catch (Exception ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", ex.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
