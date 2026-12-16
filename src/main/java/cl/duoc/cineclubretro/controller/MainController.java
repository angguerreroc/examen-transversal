package cl.duoc.cineclubretro.controller;

import cl.duoc.cineclubretro.HelloApplication;
import cl.duoc.cineclubretro.model.EstadoArriendo;
import cl.duoc.cineclubretro.model.TituloArriendo;
import cl.duoc.cineclubretro.repository.CineClubRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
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

        colEstado.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);
                if (empty || estado == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(estado);
                    switch (estado.toUpperCase()) {
                        case "RESERVADO", "ARRENDADO", "ACTIVO" -> setStyle("-fx-text-fill: #B45309; -fx-font-weight: bold;");
                        case "DEVUELTO" -> setStyle("-fx-text-fill: #15803D; -fx-font-weight: bold;");
                        case "EN_REVISION" -> setStyle("-fx-text-fill: #B91C1C; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });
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
    private void onNuevoSocio() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Registrar Nuevo Socio");
        dialog.setHeaderText("Ingrese los datos del nuevo socio del videoclub");

        ButtonType btnGuardar = new ButtonType("Guardar Socio", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 40, 15, 20));

        TextField txtRut = new TextField();
        txtRut.setPromptText("Ej: 12345678-9 (máx 12)");

        TextField txtNombreCompleto = new TextField();
        txtNombreCompleto.setPromptText("Nombre y apellido");

        TextField txtTelefono = new TextField();
        txtTelefono.setPromptText("Ej: 912345678 (9 dígitos)");

        grid.add(new Label("RUT *:"), 0, 0);
        grid.add(txtRut, 1, 0);
        grid.add(new Label("Nombre Completo *:"), 0, 1);
        grid.add(txtNombreCompleto, 1, 1);
        grid.add(new Label("Teléfono *:"), 0, 2);
        grid.add(txtTelefono, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnGuardar) {
            String rut = txtRut.getText().trim();
            String nombre = txtNombreCompleto.getText().trim();
            String telefono = txtTelefono.getText().trim();

            if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos obligatorios",
                        "Debes ingresar RUT, Nombre Completo y Teléfono del socio.");
                return;
            }

            try {
                repository.registrarSocio(rut, nombre, telefono);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Socio Registrado",
                        "El socio " + nombre + " fue registrado correctamente en la base de datos.");
            } catch (IllegalArgumentException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar socio",
                        "No se pudo registrar el socio en MySQL:\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void onNuevaPelicula() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Agregar Nueva Película");
        dialog.setHeaderText("Ingrese los datos de la película para el catálogo");

        ButtonType btnGuardar = new ButtonType("Guardar Película", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 40, 15, 20));

        TextField txtTitulo = new TextField();
        txtTitulo.setPromptText("Ej: Volver al Futuro");

        TextField txtGenero = new TextField();
        txtGenero.setPromptText("Ej: Ciencia Ficción");

        TextField txtAnio = new TextField();
        txtAnio.setPromptText("Ej: 1985");

        TextField txtStock = new TextField();
        txtStock.setPromptText("Ej: 5");

        grid.add(new Label("Título *:"), 0, 0);
        grid.add(txtTitulo, 1, 0);
        grid.add(new Label("Género *:"), 0, 1);
        grid.add(txtGenero, 1, 1);
        grid.add(new Label("Año:"), 0, 2);
        grid.add(txtAnio, 1, 2);
        grid.add(new Label("Stock disponible *:"), 0, 3);
        grid.add(txtStock, 1, 3);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnGuardar) {
            String titulo = txtTitulo.getText().trim();
            String genero = txtGenero.getText().trim();
            String anioStr = txtAnio.getText().trim();
            String stockStr = txtStock.getText().trim();

            if (titulo.isEmpty() || genero.isEmpty() || stockStr.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos obligatorios",
                        "Debes completar Título, Género y Stock.");
                return;
            }

            try {
                int anio = anioStr.isEmpty() ? 2000 : Integer.parseInt(anioStr);
                int stock = Integer.parseInt(stockStr);

                repository.registrarPelicula(titulo, genero, anio, stock);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Película Agregada",
                        "La película '" + titulo + "' se agregó al catálogo.");
            } catch (NumberFormatException e) {
                mostrarAlerta(Alert.AlertType.WARNING, "Formato inválido",
                        "El Año y el Stock deben ser números enteros.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                        "No se pudo guardar la película:\n" + e.getMessage());
            }
        }
    }

    @FXML
    private void onNuevoUsuario() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Registrar Nuevo Usuario");
        dialog.setHeaderText("Crear cuenta de acceso para operador o administrador");

        ButtonType btnGuardar = new ButtonType("Crear Usuario", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20, 40, 15, 20));

        TextField txtUsername = new TextField();
        txtUsername.setPromptText("Ej: jperez");

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Contraseña");

        ComboBox<String> cmbRol = new ComboBox<>();
        cmbRol.getItems().addAll("OPERADOR", "ADMIN");
        cmbRol.setValue("OPERADOR");

        grid.add(new Label("Usuario *:"), 0, 0);
        grid.add(txtUsername, 1, 0);
        grid.add(new Label("Contraseña *:"), 0, 1);
        grid.add(txtPassword, 1, 1);
        grid.add(new Label("Rol *:"), 0, 2);
        grid.add(cmbRol, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> resultado = dialog.showAndWait();
        if (resultado.isPresent() && resultado.get() == btnGuardar) {
            String username = txtUsername.getText().trim();
            String password = txtPassword.getText().trim();
            String rol = cmbRol.getValue();

            if (username.isEmpty() || password.isEmpty()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos obligatorios",
                        "Debes ingresar un nombre de usuario y una contraseña.");
                return;
            }

            try {
                repository.registrarUsuario(username, password, rol);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Usuario Creado",
                        "El usuario '" + username + "' (" + rol + ") fue registrado con éxito.");
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos",
                        "No se pudo crear el usuario:\n" + e.getMessage());
            }
        }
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
                    "Selecciona un arriendo de la tabla para gestionar su estado o devolución.");
            return;
        }

        if (seleccionado.getEstado() == EstadoArriendo.DEVUELTO) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación no permitida",
                    "El título ya se encuentra en estado DEVUELTO.");
            return;
        }

        // Si está en RESERVADO, permite marcarlo como ARRENDADO o procesarlo directamente
        if (seleccionado.getEstado() == EstadoArriendo.RESERVADO) {
            Alert flujoReserva = new Alert(Alert.AlertType.CONFIRMATION);
            flujoReserva.setTitle("Gestionar Reserva");
            flujoReserva.setHeaderText("Título reservado: " + seleccionado.getCodigo() + " - " + seleccionado.getNombrePelicula());
            flujoReserva.setContentText("¿Deseas entregar la película al socio (Arrendado) o registrar su devolución?");

            ButtonType btnEntregar = new ButtonType("Marcar como Arrendado");
            ButtonType btnDevolver = new ButtonType("Procesar Devolución");
            ButtonType btnCancelar = ButtonType.CANCEL;
            flujoReserva.getButtonTypes().setAll(btnEntregar, btnDevolver, btnCancelar);

            Optional<ButtonType> opReserva = flujoReserva.showAndWait();
            if (opReserva.isEmpty() || opReserva.get() == btnCancelar) {
                return;
            }
            if (opReserva.get() == btnEntregar) {
                try {
                    boolean actualizado = repository.cambiarEstadoTitulo(seleccionado.getIdTitulo(), EstadoArriendo.ARRENDADO);
                    if (!actualizado) {
                        mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se pudo actualizar el estado a ARRENDADO.");
                    }
                    cargarDatosDesdeBD();
                } catch (SQLException e) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
                }
                return;
            }
        }

        // Si está en EN_REVISION, permite finalizar como DEVUELTO y emitir recibo
        if (seleccionado.getEstado() == EstadoArriendo.EN_REVISION) {
            CheckBox chkAtrasadoRev = new CheckBox("¿Hubo retraso en la entrega?");
            Dialog<ButtonType> dlgRev = new Dialog<>();
            dlgRev.setTitle("Finalizar Revisión");
            dlgRev.setHeaderText("Cerrar revisión de " + seleccionado.getCodigo() + " - " + seleccionado.getNombrePelicula());
            VBox boxRev = new VBox(10, new Label("El título pasará a estado DEVUELTO."), chkAtrasadoRev);
            boxRev.setPadding(new Insets(15));
            dlgRev.getDialogPane().setContent(boxRev);
            dlgRev.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

            Optional<ButtonType> respRev = dlgRev.showAndWait();
            if (respRev.isPresent() && respRev.get() == ButtonType.OK) {
                try {
                    seleccionado.setEstado(EstadoArriendo.DEVUELTO);
                    boolean actualizado = repository.cambiarEstadoTitulo(seleccionado.getIdTitulo(), EstadoArriendo.DEVUELTO);
                    if (!actualizado) {
                        mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se pudo actualizar el estado a DEVUELTO.");
                        return;
                    }
                    String recibo = seleccionado.generarReciboDevolucion(chkAtrasadoRev.isSelected());
                    cargarDatosDesdeBD();
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Recibo de Devolución", recibo);
                } catch (SQLException e) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
                }
            }
            return;
        }

        // Devolución desde ARRENDADO (o directa desde RESERVADO)
        Dialog<ButtonType> confirm = new Dialog<>();
        confirm.setTitle("Procesar Devolución");
        confirm.setHeaderText("Devolución de " + seleccionado.getCodigo() + " - " + seleccionado.getNombrePelicula());

        CheckBox chkAtrasado = new CheckBox("Entrega con atraso");
        VBox contenido = new VBox(12,
                new Label("¿El disco/caja requiere revisión técnica antes de marcarlo como devuelto?"),
                chkAtrasado
        );
        contenido.setPadding(new Insets(15));
        confirm.getDialogPane().setContent(contenido);

        ButtonType btnNormal = new ButtonType("Devolución normal");
        ButtonType btnRevision = new ButtonType("Enviar a revisión");
        ButtonType btnCancelar = ButtonType.CANCEL;
        confirm.getDialogPane().getButtonTypes().setAll(btnNormal, btnRevision, btnCancelar);

        Optional<ButtonType> resultado = confirm.showAndWait();
        if (resultado.isEmpty() || resultado.get() == btnCancelar) {
            return;
        }

        boolean enviarRevision = resultado.get() == btnRevision;
        boolean atrasado = chkAtrasado.isSelected();

        try {
            seleccionado.procesarDevolucion(enviarRevision);
            boolean actualizado = repository.cambiarEstadoTitulo(seleccionado.getIdTitulo(), seleccionado.getEstado());
            if (!actualizado) {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se pudo actualizar el estado en la base de datos.");
                return;
            }
            String recibo = seleccionado.generarReciboDevolucion(atrasado);
            cargarDatosDesdeBD();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Recibo de Devolución", recibo);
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
                boolean eliminado = repository.eliminarTitulo(seleccionado.getIdTitulo());
                if (!eliminado) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios",
                            "El registro ya no existía en la base de datos.");
                }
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