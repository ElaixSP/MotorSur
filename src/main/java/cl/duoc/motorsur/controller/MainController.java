package cl.duoc.motorsur.controller;

import cl.duoc.motorsur.App;
import cl.duoc.motorsur.exception.PersistenciaException;
import cl.duoc.motorsur.exception.ReglaNegocioException;
import cl.duoc.motorsur.model.Auto;
import cl.duoc.motorsur.model.Camion;
import cl.duoc.motorsur.model.EstadoVehiculo;
import cl.duoc.motorsur.model.Inspeccionable;
import cl.duoc.motorsur.model.Motocicleta;
import cl.duoc.motorsur.model.Vehiculo;
import cl.duoc.motorsur.repository.MotorSurRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista principal: tabla, búsqueda en tiempo real, filtro por tipo,
 * indicadores y acciones (nuevo, editar, eliminar). Solo se comunica con el Repository.
 */
public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String TODOS = "Todos";
    private static final String[] CLASES_ESTADO = {
            EstadoVehiculo.RECIBIDO.getClaseCss(), EstadoVehiculo.EN_REPARACION.getClaseCss(),
            EstadoVehiculo.LISTO.getClaseCss(), EstadoVehiculo.ENTREGADO.getClaseCss()};

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colVehiculo;
    @FXML private TableColumn<Vehiculo, String> colPropietario;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, String> colCosto;

    @FXML private Label lblDetalle;
    @FXML private Label lblTotalVehiculos;
    @FXML private Label lblSumaCostos;
    @FXML private Label lblMensaje;

    private MotorSurRepository repositorio;
    private final ObservableList<Vehiculo> datos = FXCollections.observableArrayList();
    private FilteredList<Vehiculo> filtrados;

    /** Configura el estado inicial de la vista (se ejecuta al cargar el FXML). */
    @FXML
    private void initialize() {
        cbFiltroTipo.setItems(FXCollections.observableArrayList(TODOS, Auto.TIPO, Motocicleta.TIPO, Camion.TIPO));
        cbFiltroTipo.setValue(TODOS);

        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colVehiculo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMarca() + " " + c.getValue().getModelo() + " (" + c.getValue().getAnio() + ")"));
        colPropietario.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPropietario().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().getEtiqueta()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(formatearPesos(c.getValue().getCostoFinal())));
        tabla.setPlaceholder(new Label("No hay vehículos para mostrar."));

        // La tabla se respalda en una colección observable: base -> filtrada -> ordenada
        filtrados = new FilteredList<>(datos, v -> true);
        SortedList<Vehiculo> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        // Requisito I2: cada fila toma el estilo de su estado
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Vehiculo vehiculo, boolean vacia) {
                super.updateItem(vehiculo, vacia);
                getStyleClass().removeAll(CLASES_ESTADO);
                if (!vacia && vehiculo != null) {
                    getStyleClass().add(vehiculo.getEstado().getClaseCss());
                }
            }
        });

        // Búsqueda en tiempo real + filtro por tipo (se combinan)
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> mostrarDetalle(actual));
        mostrarDetalle(null);
    }

    /** Recibe el Repository desde App y carga los datos iniciales. */
    public void iniciar(MotorSurRepository repositorio) {
        this.repositorio = repositorio;
        recargar("Datos cargados desde la base de datos.");
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el vehículo " + seleccionado.getPatente() + " de " + seleccionado.getPropietario().getNombre() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.getDialogPane().getStylesheets().add(App.hojaEstilos());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }
        try {
            repositorio.eliminar(seleccionado);
            refrescarTabla();
            mostrarExito("Vehículo " + seleccionado.getPatente() + " eliminado correctamente.");
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Abre la vista secundaria (formulario) como ventana modal y espera a que se cierre. */
    private void abrirFormulario(Vehiculo aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Scene escena = new Scene(loader.load());
            escena.getStylesheets().add(App.hojaEstilos());

            FormularioController formulario = loader.getController();
            formulario.iniciar(repositorio, aEditar);   // transferencia de datos entre controladores

            Stage ventana = new Stage();
            ventana.setTitle(aEditar == null ? "Nuevo vehículo" : "Editar vehículo " + aEditar.getPatente());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setScene(escena);
            ventana.showAndWait();

            if (formulario.isGuardado()) {
                refrescarTabla();
                mostrarExito(formulario.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    /** Vuelve a leer desde la base de datos (vía Repository) y actualiza tabla e indicadores. */
    private void recargar(String mensajeExito) {
        try {
            repositorio.cargar();
            refrescarTabla();
            mostrarInfo(mensajeExito);
        } catch (PersistenciaException e) {
            datos.clear();
            actualizarIndicadores();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void refrescarTabla() {
        datos.setAll(repositorio.listarVehiculos());
        actualizarIndicadores();
        mostrarDetalle(tabla.getSelectionModel().getSelectedItem());
    }

    /** Requisito I4: cantidad de vehículos y suma de costos, siempre visibles. */
    private void actualizarIndicadores() {
        lblTotalVehiculos.setText("Vehículos registrados: " + repositorio.cantidadVehiculos());
        lblSumaCostos.setText("Suma de costos estimados: " + formatearPesos(repositorio.sumaCostos()));
    }

    private void aplicarFiltro() {
        String texto = normalizar(txtBuscar.getText());
        String tipo = cbFiltroTipo.getValue();
        filtrados.setPredicate(v -> {
            boolean coincideTipo = tipo == null || TODOS.equals(tipo) || tipo.equals(v.getTipo());
            boolean coincideTexto = texto.isEmpty()
                    || normalizar(v.getPatente()).contains(texto)
                    || normalizar(v.getPropietario().getRut()).contains(texto)
                    || normalizar(v.getPropietario().getNombre()).contains(texto)
                    || normalizar(v.getPropietario().getTelefono()).contains(texto);
            return coincideTipo && coincideTexto;
        });
    }

    private String normalizar(String texto) {
        return texto == null ? "" : texto.trim().toLowerCase().replace(".", "").replace("-", "");
    }

    private void mostrarDetalle(Vehiculo v) {
        if (v == null) {
            lblDetalle.setText("Seleccione un vehículo para ver su detalle.");
            return;
        }
        StringBuilder detalle = new StringBuilder();
        detalle.append(v.getTipo()).append(" ").append(v.getMarca()).append(" ").append(v.getModelo())
                .append(" · ").append(String.format(LOCALE_CL, "%,d", v.getKilometraje())).append(" km");
        if (v instanceof Inspeccionable inspeccionable) {
            detalle.append(" · ").append(inspeccionable.getDetalleInspeccion());
        }
        if (v.getPorcentajeDescuento() > 0) {
            detalle.append(" · Descuento aplicado: ").append((int) v.getPorcentajeDescuento()).append("%");
        }
        lblDetalle.setText(detalle.toString());
    }

    private String formatearPesos(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "mensaje-error");
    }

    private void mostrarMensaje(String mensaje, String clase) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().add(clase);
        lblMensaje.setText(mensaje);
    }
}
