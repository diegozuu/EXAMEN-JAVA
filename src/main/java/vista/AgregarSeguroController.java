package vista;

import controlador.ControladorSeguros;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.*;

/**
 * Controlador JavaFX para AgregarSeguro.fxml (RF1, RF6).
 * - Cliente: campos nuevos (RUT, Nombre, Teléfono, Correo).
 * - Código, Estado, Porcentaje y Descripciones: bloqueados (solo lectura).
 * - Tipo de seguro: editable con habilitación dinámica de campos propios.
 */
public class AgregarSeguroController {

    private ControladorSeguros controlador;
    private boolean guardadoExitoso = false;

    @FXML private TextField txtClienteRut;
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteTelefono;
    @FXML private TextField txtClienteCorreo;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<TipoSeguro> cmbTipo;
    @FXML private TextField txtEstado;
    @FXML private TextField txtPorcentajeCobertura;
    @FXML private TextArea txtDescGeneral;
    @FXML private TextArea txtDescDetallada;
    @FXML private Label lblPrimaEstimada;

    @FXML private Spinner<Integer> spnTopeConsultas;
    @FXML private TextField txtCopagoFijo;

    @FXML private Spinner<Integer> spnEspecialidades;
    @FXML private CheckBox chkUrgenciaDental;

    @FXML private Spinner<Integer> spnReembolsoUF;
    @FXML private CheckBox chkCoberturaInternacional;

    @FXML
    public void initialize() {
        cmbTipo.getItems().setAll(TipoSeguro.values());
        cmbTipo.getSelectionModel().select(TipoSeguro.BASICO);

        spnTopeConsultas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 12, 6));
        spnEspecialidades.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 4));
        spnReembolsoUF.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(50, 1000, 300, 25));

        txtCodigo.setEditable(false);
        txtEstado.setEditable(false);
        txtEstado.setText(EstadoPoliza.SOLICITUD.getEtiqueta());
        txtPorcentajeCobertura.setEditable(false);
        txtDescGeneral.setEditable(false);
        txtDescDetallada.setEditable(false);

        cmbTipo.valueProperty().addListener((obs, o, n) -> {
            actualizarCamposPorTipo();
            actualizarDatosFijosPlan();
            recalcularVistaPreviaPrima();
        });
        spnTopeConsultas.valueProperty().addListener((obs, o, n) -> recalcularVistaPreviaPrima());
        txtCopagoFijo.textProperty().addListener((obs, o, n) -> recalcularVistaPreviaPrima());
        spnEspecialidades.valueProperty().addListener((obs, o, n) -> recalcularVistaPreviaPrima());
        chkUrgenciaDental.selectedProperty().addListener((obs, o, n) -> recalcularVistaPreviaPrima());
        spnReembolsoUF.valueProperty().addListener((obs, o, n) -> recalcularVistaPreviaPrima());
        chkCoberturaInternacional.selectedProperty().addListener((obs, o, n) -> recalcularVistaPreviaPrima());

        actualizarCamposPorTipo();
        actualizarDatosFijosPlan();
        recalcularVistaPreviaPrima();
    }

    public void setControlador(ControladorSeguros controlador) {
        this.controlador = controlador;
        txtCodigo.setText(controlador.sugerirSiguienteCodigo());
        recalcularVistaPreviaPrima();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void actualizarCamposPorTipo() {
        TipoSeguro tipo = cmbTipo.getValue();
        boolean esBasico = (tipo == TipoSeguro.BASICO);
        boolean esNormal = (tipo == TipoSeguro.NORMAL);
        boolean esPremium = (tipo == TipoSeguro.PREMIUM);

        spnTopeConsultas.setDisable(!esBasico);
        txtCopagoFijo.setDisable(!esBasico);

        spnEspecialidades.setDisable(!esNormal);
        chkUrgenciaDental.setDisable(!esNormal);

        spnReembolsoUF.setDisable(!esPremium);
        chkCoberturaInternacional.setDisable(!esPremium);
    }

    private void actualizarDatosFijosPlan() {
        TipoSeguro tipo = cmbTipo.getValue();
        if (tipo == TipoSeguro.BASICO) {
            txtPorcentajeCobertura.setText("50");
            txtDescGeneral.setText("Plan de protección médica esencial pensado para cubrir atenciones ambulatorias primarias.");
            txtDescDetallada.setText("Brinda acceso a consultas generales, exámenes de laboratorio básicos y urgencias ambulatorias simples.");
        } else if (tipo == TipoSeguro.NORMAL) {
            txtPorcentajeCobertura.setText("75");
            txtDescGeneral.setText("Plan de cobertura equilibrada con acceso a médicos especialistas y prestaciones de mediana complejidad.");
            txtDescDetallada.setText("Incluye consultas especializadas, imagenología, tratamientos ambulatorios y urgencia dental.");
        } else if (tipo == TipoSeguro.PREMIUM) {
            txtPorcentajeCobertura.setText("100");
            txtDescGeneral.setText("Plan de alta cobertura diseñado para entregar atención hospitalaria integral y respaldo internacional.");
            txtDescDetallada.setText("Incluye consultas, hospitalización, cirugías, exámenes de alta complejidad y cobertura en el extranjero.");
        }
    }

    private void recalcularVistaPreviaPrima() {
        try {
            Cliente dummy = new Cliente(1, "11.111.111-1", "Vista Previa", "900000000", "demo@ejemplo.cl");
            String codigoTemp = (txtCodigo.getText() == null || txtCodigo.getText().trim().isEmpty())
                    ? "POL-100104" : txtCodigo.getText().trim().toUpperCase();
            Seguro temp = construirObjetoSeguro(dummy, codigoTemp);
            lblPrimaEstimada.setText(String.format("Prima mensual estimada: $%,.0f", temp.calcularPrimaMensual()));
        } catch (Exception ex) {
            lblPrimaEstimada.setText("Prima mensual estimada: complete valores válidos");
        }
    }

    private Seguro construirObjetoSeguro(Cliente cliente, String codigo) throws ValidacionException {
        TipoSeguro tipo = cmbTipo.getValue();
        double cobertura = Double.parseDouble(txtPorcentajeCobertura.getText().trim());
        String descGen = txtDescGeneral.getText();
        String descDet = txtDescDetallada.getText();

        if (tipo == TipoSeguro.BASICO) {
            int tope = spnTopeConsultas.getValue();
            double copago;
            try {
                copago = Double.parseDouble(txtCopagoFijo.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidacionException("El copago fijo por consulta debe ser un número válido (entre 2000 y 15000).");
            }
            return new SeguroBasico(0, codigo, cliente, descGen, descDet, cobertura, EstadoPoliza.SOLICITUD, tope, copago);
        } else if (tipo == TipoSeguro.NORMAL) {
            int esp = spnEspecialidades.getValue();
            boolean dental = chkUrgenciaDental.isSelected();
            return new SeguroNormal(0, codigo, cliente, descGen, descDet, cobertura, EstadoPoliza.SOLICITUD, esp, dental);
        } else if (tipo == TipoSeguro.PREMIUM) {
            int uf = spnReembolsoUF.getValue();
            boolean intl = chkCoberturaInternacional.isSelected();
            return new SeguroPremium(0, codigo, cliente, descGen, descDet, cobertura, EstadoPoliza.SOLICITUD, intl, uf);
        }
        throw new ValidacionException("Debe seleccionar un tipo de seguro válido.");
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente cliente = controlador.obtenerORegistrarCliente(
                txtClienteRut.getText(),
                txtClienteNombre.getText(),
                txtClienteTelefono.getText(),
                txtClienteCorreo.getText()
            );

            Seguro nuevaPoliza = construirObjetoSeguro(cliente, txtCodigo.getText().trim().toUpperCase());
            controlador.registrarPoliza(nuevaPoliza);

            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro exitoso",
                "Seguro " + nuevaPoliza.getCodigo() + " agregado correctamente.\n" +
                "Prima mensual: $" + String.format("%,.0f", nuevaPoliza.calcularPrimaMensual()));

            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException ve) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", ve.getMessage());
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error al guardar en base de datos:\n" + ex.getMessage());
        }
    }

    @FXML
    private void onVolver() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
