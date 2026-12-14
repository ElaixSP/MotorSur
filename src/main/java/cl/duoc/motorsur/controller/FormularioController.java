package cl.duoc.motorsur.controller;

import cl.duoc.motorsur.config.Variantes;
import cl.duoc.motorsur.exception.PersistenciaException;
import cl.duoc.motorsur.exception.ReglaNegocioException;
import cl.duoc.motorsur.model.Auto;
import cl.duoc.motorsur.model.Camion;
import cl.duoc.motorsur.model.EstadoVehiculo;
import cl.duoc.motorsur.model.Motocicleta;
import cl.duoc.motorsur.model.Propietario;
import cl.duoc.motorsur.model.Vehiculo;
import cl.duoc.motorsur.repository.MotorSurRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador de la vista secundaria: formulario para registrar o editar un vehículo.
 * Valida los datos antes de enviarlos al Repository y muestra mensajes descriptivos.
 */
public class FormularioController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtKilometraje;
    @FXML private ComboBox<EstadoVehiculo> cbEstado;

    @FXML private TextField txtPuertas;
    @FXML private ComboBox<String> cbCombustible;
    @FXML private TextField txtCilindrada;
    @FXML private ComboBox<String> cbUso;
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtEjes;

    @FXML private ComboBox<Propietario> cbPropietario;
    @FXML private CheckBox chkNuevoPropietario;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private MotorSurRepository repositorio;
    private Vehiculo enEdicion;
    private boolean guardado;
    private String mensajeResultado = "";

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Auto.TIPO, Motocicleta.TIPO, Camion.TIPO));
        cbCombustible.setItems(FXCollections.observableArrayList(Auto.COMBUSTIBLES));
        cbUso.setItems(FXCollections.observableArrayList(Motocicleta.USOS));
        cbEstado.setItems(FXCollections.observableArrayList(EstadoVehiculo.values()));

        // RF6: al elegir el tipo solo quedan habilitados sus datos propios
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        chkNuevoPropietario.selectedProperty().addListener((obs, anterior, actual) -> actualizarPropietario());

        cbEstado.setValue(EstadoVehiculo.RECIBIDO);
        cbEstado.setDisable(true);   // al registrar, siempre parte en el primer estado
        actualizarCamposPorTipo();
        actualizarPropietario();
        limpiarError();
    }

    /**
     * Recibe los datos desde la vista principal.
     *
     * @param aEditar vehículo a editar, o null para registrar uno nuevo.
     */
    public void iniciar(MotorSurRepository repositorio, Vehiculo aEditar) {
        this.repositorio = repositorio;
        this.enEdicion = aEditar;
        cbPropietario.setItems(FXCollections.observableArrayList(repositorio.listarPropietarios()));

        if (aEditar == null) {
            lblTitulo.setText("Nuevo vehículo");
            return;
        }
        lblTitulo.setText("Editar vehículo " + aEditar.getPatente());
        btnGuardar.setText("Guardar cambios");
        cargarDatos(aEditar);
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onGuardar() {
        limpiarError();
        Vehiculo vehiculo;
        try {
            vehiculo = construirDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                repositorio.registrar(vehiculo);
                mensajeResultado = "Vehículo " + vehiculo.getPatente() + " registrado correctamente.";
            } else {
                repositorio.actualizar(vehiculo);
                mensajeResultado = "Vehículo " + vehiculo.getPatente() + " actualizado correctamente.";
            }
            guardado = true;
            cerrar();
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ---------------------------------------------------------------- apoyo

    /** Valida los campos y arma el objeto del tipo elegido (el modelo valida cada dato). */
    private Vehiculo construirDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: seleccione el tipo de vehículo.");
        }
        String patente = txtPatente.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        int anio = leerEntero(txtAnio.getText(), "Año de fabricación: debe ser un número entero.");
        int km = leerEntero(txtKilometraje.getText(), "Kilometraje: debe ser un número entero.");
        Propietario propietario = obtenerPropietario();

        Vehiculo vehiculo;
        switch (tipo) {
            case Auto.TIPO -> vehiculo = new Auto(patente, marca, modelo, anio, km, propietario,
                    leerEntero(txtPuertas.getText(), "Cantidad de puertas: debe ser un número entero."),
                    cbCombustible.getValue());
            case Motocicleta.TIPO -> vehiculo = new Motocicleta(patente, marca, modelo, anio, km, propietario,
                    leerEntero(txtCilindrada.getText(), "Cilindrada: debe ser un número entero."),
                    cbUso.getValue());
            default -> vehiculo = new Camion(patente, marca, modelo, anio, km, propietario,
                    leerDecimal(txtCapacidad.getText(), "Capacidad de carga: debe ser un número."),
                    leerEntero(txtEjes.getText(), "Cantidad de ejes: debe ser un número entero."));
        }

        if (enEdicion != null) {
            vehiculo.setId(enEdicion.getId());
            vehiculo.setEstado(cbEstado.getValue());
        }
        return vehiculo;
    }

    private Propietario obtenerPropietario() {
        if (chkNuevoPropietario.isSelected()) {
            return new Propietario(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        Propietario seleccionado = cbPropietario.getValue();
        if (seleccionado == null) {
            throw new IllegalArgumentException("Propietario: seleccione uno registrado o marque \"Registrar un propietario nuevo\".");
        }
        return seleccionado;
    }

    private void cargarDatos(Vehiculo v) {
        cbTipo.setValue(v.getTipo());
        cbTipo.setDisable(true);
        txtPatente.setText(v.getPatente());
        txtPatente.setDisable(true);          // el identificador no es editable
        txtMarca.setText(v.getMarca());
        txtModelo.setText(v.getModelo());
        txtAnio.setText(String.valueOf(v.getAnio()));
        txtKilometraje.setText(String.valueOf(v.getKilometraje()));

        if (v instanceof Auto a) {
            txtPuertas.setText(String.valueOf(a.getPuertas()));
            cbCombustible.setValue(a.getCombustible());
        } else if (v instanceof Motocicleta m) {
            txtCilindrada.setText(String.valueOf(m.getCilindrada()));
            cbUso.setValue(m.getUso());
        } else if (v instanceof Camion c) {
            txtCapacidad.setText(String.valueOf(c.getCapacidadCarga()));
            txtEjes.setText(String.valueOf(c.getEjes()));
        }

        // El propietario no cambia al editar
        cbPropietario.getItems().stream()
                .filter(p -> p.getId() == v.getPropietario().getId())
                .findFirst().ifPresent(cbPropietario::setValue);
        cbPropietario.setDisable(true);
        chkNuevoPropietario.setDisable(true);

        // Estado: con R1 solo el actual y el siguiente; sin R1, cualquiera
        cbEstado.setDisable(false);
        if (Variantes.R1_AVANCE_ESTADO) {
            EstadoVehiculo siguiente = v.getEstado().siguiente();
            cbEstado.setItems(siguiente == null
                    ? FXCollections.observableArrayList(v.getEstado())
                    : FXCollections.observableArrayList(v.getEstado(), siguiente));
        }
        cbEstado.setValue(v.getEstado());
    }

    private void actualizarCamposPorTipo() {
        boolean auto = Auto.TIPO.equals(cbTipo.getValue());
        boolean moto = Motocicleta.TIPO.equals(cbTipo.getValue());
        boolean camion = Camion.TIPO.equals(cbTipo.getValue());
        txtPuertas.setDisable(!auto);
        cbCombustible.setDisable(!auto);
        txtCilindrada.setDisable(!moto);
        cbUso.setDisable(!moto);
        txtCapacidad.setDisable(!camion);
        txtEjes.setDisable(!camion);
    }

    private void actualizarPropietario() {
        boolean nuevo = chkNuevoPropietario.isSelected();
        txtRut.setDisable(!nuevo);
        txtNombre.setDisable(!nuevo);
        txtTelefono.setDisable(!nuevo);
        if (enEdicion == null) {
            cbPropietario.setDisable(nuevo);
        }
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void limpiarError() {
        lblError.setText("");
        lblError.setVisible(false);
        lblError.setManaged(false);
    }

    private void cerrar() {
        ((Stage) lblError.getScene().getWindow()).close();
    }
}
