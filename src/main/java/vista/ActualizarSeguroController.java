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
 * Controlador JavaFX para ActualizarSeguro.fxml (RF4, RF6).
 * - Muestra únicamente los datos del cliente actual para editarlos.
 * - Permite editar Código, Tipo de seguro, Estado y datos específicos del tipo.
 * - Mantiene bloqueados Porcentaje y Descripciones del plan.
 */
public class ActualizarSeguroController {

    private ControladorSeguros controlador;
    private Seguro polizaOriginal;
    private boolean guardadoExitoso = false;

    @FXML private TextField txtClienteRut;
    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteTelefono;
    @FXML private TextField txtClienteCorreo;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<TipoSeguro> cmbTipo;
    @FXML private ComboBox<EstadoPoliza> cmbEstado;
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
        cmbEstado.getItems().setAll(EstadoPoliza.values());

        spnTopeConsultas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 12, 6));
        spnEspecialidades.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 4));
        spnReembolsoUF.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(50, 1000, 300, 25));

        txtCodigo.setEditable(true);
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
    }

    public void inicializarEdicion(ControladorSeguros controlador, Seguro polizaAEditar) {
        this.controlador = controlador;
        this.polizaOriginal = polizaAEditar;

        Cliente c = polizaOriginal.getCliente();
        txtClienteRut.setText(c.getRut());
        txtClienteNombre.setText(c.getNombreCompleto());
        txtClienteTelefono.setText(c.getTelefono());
        txtClienteCorreo.setText(c.getCorreo());

        txtCodigo.setText(polizaOriginal.getCodigo());
        cmbTipo.getSelectionModel().select(polizaOriginal.getTipoSeguro());
        cmbEstado.getSelectionModel().select(polizaOriginal.getEstado());

        if (polizaOriginal instanceof SeguroBasico) {
            SeguroBasico sb = (SeguroBasico) polizaOriginal;
            spnTopeConsultas.getValueFactory().setValue(sb.getTopeConsultasAnuales());
            txtCopagoFijo.setText(String.valueOf((int) sb.getCopagoFijoConsulta()));
        } else if (polizaOriginal instanceof SeguroNormal) {
            SeguroNormal sn = (SeguroNormal) polizaOriginal;
            spnEspecialidades.getValueFactory().setValue(sn.getCantidadEspecialidades());
            chkUrgenciaDental.setSelected(sn.isIncluyeUrgenciaDental());
        } else if (polizaOriginal instanceof SeguroPremium) {
            SeguroPremium sp = (SeguroPremium) polizaOriginal;
            spnReembolsoUF.getValueFactory().setValue(sp.getMontoReembolsoAnualUF());
            chkCoberturaInternacional.setSelected(sp.isCoberturaInternacional());
        }

        actualizarCamposPorTipo();
        actualizarDatosFijosPlan();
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
        if (polizaOriginal == null) return;
        try {
            Cliente dummy = new Cliente(polizaOriginal.getCliente().getId(), "11.111.111-1", "Vista Previa", "900000000", "demo@ejemplo.cl");
            Seguro temp = construirObjetoSeguro(dummy);
            lblPrimaEstimada.setText(String.format("Prima mensual estimada: $%,.0f", temp.calcularPrimaMensual()));
        } catch (Exception ex) {
            lblPrimaEstimada.setText("Prima mensual estimada: complete valores válidos");
        }
    }

    private Seguro construirObjetoSeguro(Cliente cliente) throws ValidacionException {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        TipoSeguro tipo = cmbTipo.getValue();
        EstadoPoliza estado = cmbEstado.getValue();
        double cobertura = Double.parseDouble(txtPorcentajeCobertura.getText().trim());
        String descGen = txtDescGeneral.getText();
        String descDet = txtDescDetallada.getText();
        int id = polizaOriginal.getId();

        if (tipo == TipoSeguro.BASICO) {
            int tope = spnTopeConsultas.getValue();
            double copago;
            try {
                copago = Double.parseDouble(txtCopagoFijo.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidacionException("El copago fijo por consulta debe ser un número válido (entre 2000 y 15000).");
            }
            return new SeguroBasico(id, codigo, cliente, descGen, descDet, cobertura, estado, tope, copago);
        } else if (tipo == TipoSeguro.NORMAL) {
            int esp = spnEspecialidades.getValue();
            boolean dental = chkUrgenciaDental.isSelected();
            return new SeguroNormal(id, codigo, cliente, descGen, descDet, cobertura, estado, esp, dental);
        } else if (tipo == TipoSeguro.PREMIUM) {
            int uf = spnReembolsoUF.getValue();
            boolean intl = chkCoberturaInternacional.isSelected();
            return new SeguroPremium(id, codigo, cliente, descGen, descDet, cobertura, estado, intl, uf);
        }
        throw new ValidacionException("Debe seleccionar un tipo de seguro válido.");
    }

    @FXML
    private void onGuardar() {
        try {
            Cliente clienteActualizado = controlador.actualizarCliente(
                polizaOriginal.getCliente().getId(),
                txtClienteRut.getText(),
                txtClienteNombre.getText(),
                txtClienteTelefono.getText(),
                txtClienteCorreo.getText()
            );

            Seguro polizaEditada = construirObjetoSeguro(clienteActualizado);
            controlador.actualizarPoliza(polizaEditada, polizaOriginal.getEstado());

            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización exitosa",
                "Seguro " + polizaEditada.getCodigo() + " actualizado correctamente.");

            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException ve) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", ve.getMessage());
        } catch (Exception ex) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error al actualizar en base de datos:\n" + ex.getMessage());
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
