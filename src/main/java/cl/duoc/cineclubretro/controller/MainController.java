package cl.duoc.cineclubretro.controller;

import cl.duoc.cineclubretro.HelloApplication;
import cl.duoc.cineclubretro.model.TituloArriendo;
import cl.duoc.cineclubretro.repository.CineClubRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<TituloArriendo> tblTitulos;
    @FXML private TableColumn<TituloArriendo, String> colCodigo;
    @FXML private TableColumn<TituloArriendo, String> colPelicula;
    @FXML private TableColumn<TituloArriendo, String> colTipo;
    @FXML private TableColumn<TituloArriendo, String> colDetalle;
    @FXML private TableColumn<TituloArriendo, String> colSocio;
    @FXML private TableColumn<TituloArriendo, String> colEstado;
    @FXML private TableColumn<TituloArriendo, String> colTarifa;
    @FXML private Label lblResumen;

    private final CineClubRepository repository;
    private final ObservableList<TituloArriendo> listaMaestra;
    private FilteredList<TituloArriendo> listaFiltrada;
    private final NumberFormat formatoMoneda;

    public MainController() {
        this.repository = new CineClubRepository();
        this.listaMaestra = FXCollections.observableArrayList();
        this.formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    }

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarBusquedaTiempoReal();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colPelicula.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombrePelicula()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoTitulo().name()));
        colDetalle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDetalleEspecifico()));
        colSocio.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getSocio().getNombreCompleto() + " (" + cell.getValue().getSocio().getRut() + ")"
        ));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstado().name()));
        colTarifa.setCellValueFactory(cell -> new SimpleStringProperty(
                formatoMoneda.format(cell.getValue().calcularTarifaTotal())
        ));
    }

    private void configurarBusquedaTiempoReal() {
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);

        txtBuscar.textProperty().addListener((obs, anterior, nuevoTexto) -> {
            String filtro = (nuevoTexto == null) ? "" : nuevoTexto.trim().toLowerCase();
            listaFiltrada.setPredicate(titulo -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = titulo.getCodigo().toLowerCase().contains(filtro);
                boolean coincideRut = titulo.getSocio().getRut().toLowerCase().contains(filtro);
                boolean coincideSocio = titulo.getSocio().getNombreCompleto().toLowerCase().contains(filtro);
                return coincideCodigo || coincideRut || coincideSocio;
            });
            actualizarResumen();
        });

        tblTitulos.setItems(listaFiltrada);
    }

    public void cargarDatosDesdeBD() {
        try {
            listaMaestra.setAll(repository.obtenerTodosLosTitulos());
            actualizarResumen();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                    "No se pudieron cargar los arriendos desde MySQL:\n" + e.getMessage());
        }
    }

    private void actualizarResumen() {
        int cantidad = listaFiltrada.size();
        double total = listaFiltrada.stream()
                .mapToDouble(TituloArriendo::calcularTarifaTotal)
                .sum();
        lblResumen.setText("Registros mostrados: " + cantidad + " | Total recaudado: " + formatoMoneda.format(total));
    }

    @FXML
    private void onNuevoArriendo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarArriendo() {
        TituloArriendo seleccionado = tblTitulos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Selecciona un arriendo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void abrirFormulario(TituloArriendo tituloEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("form-view.fxml"));
            Parent root = loader.load();

            FormController controller = loader.getController();
            controller.configurar(repository, tituloEditar);

            Stage dialogStage = new Stage();
            dialogStage.setTitle(tituloEditar == null ? "Nuevo Arriendo" : "Editar Arriendo");
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initOwner(tblTitulos.getScene().getWindow());
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatosDesdeBD();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de vista",
                    "No se pudo abrir el formulario secundario:\n" + e.getMessage());
        }
    }

    @FXML
    private void onProcesarDevolucion() {
        TituloArriendo seleccionado = tblTitulos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Selecciona un arriendo de la tabla para procesar su devolución.");
            return;
        }

        if (!seleccionado.puedeDevolverse()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación no permitida",
                    "El título ya fue devuelto o no se encuentra en un estado devolvible.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Procesar Devolución");
        confirm.setHeaderText("Devolución de " + seleccionado.getCodigo() + " - " + seleccionado.getNombrePelicula());
        confirm.setContentText("¿El disco/caja requiere revisión técnica antes de volver al catálogo?");

        ButtonType btnNormal = new ButtonType("Devolución normal");
        ButtonType btnRevision = new ButtonType("Enviar a revisión");
        ButtonType btnCancelar = ButtonType.CANCEL;
        confirm.getButtonTypes().setAll(btnNormal, btnRevision, btnCancelar);

        Optional<ButtonType> resultado = confirm.showAndWait();
        if (resultado.isEmpty() || resultado.get() == btnCancelar) {
            return;
        }

        boolean enviarRevision = resultado.get() == btnRevision;
        try {
            seleccionado.procesarDevolucion(enviarRevision);
            repository.cambiarEstadoTitulo(seleccionado.getIdTitulo(), seleccionado.getEstado());
            cargarDatosDesdeBD();
        } catch (IllegalStateException | SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al devolver", e.getMessage());
        }
    }

    @FXML
    private void onEliminarArriendo() {
        TituloArriendo seleccionado = tblTitulos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Selecciona un arriendo de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar el arriendo " + seleccionado.getCodigo() + "?");
        confirm.setContentText("Película: " + seleccionado.getNombrePelicula() + "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirm.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarTitulo(seleccionado.getIdTitulo());
                cargarDatosDesdeBD();
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar",
                        "No se pudo eliminar el registro:\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void onRecargar() {
        cargarDatosDesdeBD();
    }

    public CineClubRepository getRepository() {
        return repository;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}