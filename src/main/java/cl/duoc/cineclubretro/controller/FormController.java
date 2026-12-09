package cl.duoc.cineclubretro.controller;

import cl.duoc.cineclubretro.model.EdicionColeccionista;
import cl.duoc.cineclubretro.model.FormatoEstandar;
import cl.duoc.cineclubretro.model.FormatoPelicula;
import cl.duoc.cineclubretro.model.Socio;
import cl.duoc.cineclubretro.model.TipoEdicion;
import cl.duoc.cineclubretro.model.TipoTitulo;
import cl.duoc.cineclubretro.model.TituloArriendo;
import cl.duoc.cineclubretro.repository.CineClubRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.List;

public class FormController {

    @FXML private Label lblTituloForm;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtPelicula;
    @FXML private TextField txtDias;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private ComboBox<TipoTitulo> cmbTipoTitulo;

    @FXML private GridPane panelEstandar;
    @FXML private ComboBox<FormatoPelicula> cmbFormato;
    @FXML private CheckBox chkEstreno;

    @FXML private GridPane panelColeccionista;
    @FXML private ComboBox<TipoEdicion> cmbTipoEdicion;
    @FXML private CheckBox chkMaterialExtra;

    private CineClubRepository repository;
    private TituloArriendo tituloEnEdicion;
    private boolean guardadoExitoso;

    @FXML
    public void initialize() {
        cmbTipoTitulo.setItems(FXCollections.observableArrayList(TipoTitulo.values()));
        cmbFormato.setItems(FXCollections.observableArrayList(FormatoPelicula.values()));
        cmbTipoEdicion.setItems(FXCollections.observableArrayList(TipoEdicion.values()));

        cmbSocio.setConverter(new StringConverter<>() {
            @Override
            public String toString(Socio socio) {
                return (socio == null) ? "" : socio.getNombreCompleto() + " (" + socio.getRut() + ")";
            }

            @Override
            public Socio fromString(String string) {
                return null;
            }
        });

        cmbTipoTitulo.valueProperty().addListener((obs, anterior, nuevoTipo) -> actualizarCamposPorTipo(nuevoTipo));

        cmbTipoTitulo.getSelectionModel().select(TipoTitulo.ESTANDAR);
        cmbFormato.getSelectionModel().selectFirst();
        cmbTipoEdicion.getSelectionModel().selectFirst();
        actualizarCamposPorTipo(TipoTitulo.ESTANDAR);
    }

    public void configurar(CineClubRepository repository, TituloArriendo tituloEditar) {
        this.repository = repository;
        this.tituloEnEdicion = tituloEditar;

        cargarSocios();

        if (tituloEditar != null) {
            lblTituloForm.setText("Editar Arriendo — " + tituloEditar.getCodigo());
            txtCodigo.setText(tituloEditar.getCodigo());
            txtCodigo.setDisable(true);
            txtPelicula.setText(tituloEditar.getNombrePelicula());
            txtDias.setText(String.valueOf(tituloEditar.getDiasArriendo()));
            cmbSocio.getSelectionModel().select(buscarSocioCoincidente(tituloEditar.getSocio()));
            cmbTipoTitulo.setValue(tituloEditar.getTipoTitulo());
            cmbTipoTitulo.setDisable(true);

            if (tituloEditar instanceof FormatoEstandar estandar) {
                cmbFormato.setValue(estandar.getFormato());
                chkEstreno.setSelected(estandar.isEstrenoReciente());
            } else if (tituloEditar instanceof EdicionColeccionista coleccionista) {
                cmbTipoEdicion.setValue(coleccionista.getTipoEdicion());
                chkMaterialExtra.setSelected(coleccionista.isMaterialExtra());
            }
            actualizarCamposPorTipo(tituloEditar.getTipoTitulo());
        } else {
            lblTituloForm.setText("Registrar Arriendo");
            txtCodigo.setDisable(false);
            cmbTipoTitulo.setDisable(false);
        }
    }

    private void cargarSocios() {
        try {
            List<Socio> socios = repository.obtenerTodosLosSocios();
            cmbSocio.setItems(FXCollections.observableArrayList(socios));
            if (!socios.isEmpty() && tituloEnEdicion == null) {
                cmbSocio.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al cargar socios", e.getMessage());
        }
    }

    private Socio buscarSocioCoincidente(Socio objetivo) {
        if (objetivo == null) {
            return null;
        }
        return cmbSocio.getItems().stream()
                .filter(s -> s.getIdSocio() == objetivo.getIdSocio())
                .findFirst()
                .orElse(objetivo);
    }

    private void actualizarCamposPorTipo(TipoTitulo tipo) {
        boolean esEstandar = (tipo == TipoTitulo.ESTANDAR);
        boolean esColeccionista = (tipo == TipoTitulo.COLECCIONISTA);

        panelEstandar.setDisable(!esEstandar);
        cmbFormato.setDisable(!esEstandar);
        chkEstreno.setDisable(!esEstandar);
        if (!esEstandar) {
            chkEstreno.setSelected(false);
        }

        panelColeccionista.setDisable(!esColeccionista);
        cmbTipoEdicion.setDisable(!esColeccionista);
        chkMaterialExtra.setDisable(!esColeccionista);
        if (!esColeccionista) {
            chkMaterialExtra.setSelected(false);
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim();
            String pelicula = txtPelicula.getText() == null ? "" : txtPelicula.getText().trim();
            String diasTexto = txtDias.getText() == null ? "" : txtDias.getText().trim();
            Socio socio = cmbSocio.getValue();
            TipoTitulo tipo = cmbTipoTitulo.getValue();

            if (codigo.isEmpty()) {
                throw new IllegalArgumentException("El código único no puede quedar vacío.");
            }
            if (pelicula.isEmpty()) {
                throw new IllegalArgumentException("El nombre de la película no puede quedar vacío.");
            }
            if (socio == null) {
                throw new IllegalArgumentException("Debes seleccionar un socio asociado.");
            }
            if (tipo == null) {
                throw new IllegalArgumentException("Debes seleccionar un tipo de título.");
            }

            int dias;
            try {
                dias = Integer.parseInt(diasTexto);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Los días de arriendo deben ser un número entero válido.");
            }
            if (dias <= 0 || dias > 15) {
                throw new IllegalArgumentException("Los días de arriendo deben estar entre 1 y 15.");
            }

            TituloArriendo modelo;
            if (tipo == TipoTitulo.ESTANDAR) {
                FormatoPelicula formato = cmbFormato.getValue();
                if (formato == null) {
                    throw new IllegalArgumentException("Debes seleccionar un formato de película.");
                }
                if (tituloEnEdicion != null) {
                    modelo = new FormatoEstandar(
                            tituloEnEdicion.getIdTitulo(), codigo, pelicula, dias,
                            tituloEnEdicion.getEstado(), socio, formato, chkEstreno.isSelected()
                    );
                } else {
                    modelo = new FormatoEstandar(
                            codigo, pelicula, dias, socio, formato, chkEstreno.isSelected()
                    );
                }
            } else {
                TipoEdicion edicion = cmbTipoEdicion.getValue();
                if (edicion == null) {
                    throw new IllegalArgumentException("Debes seleccionar un tipo de edición.");
                }
                if (tituloEnEdicion != null) {
                    modelo = new EdicionColeccionista(
                            tituloEnEdicion.getIdTitulo(), codigo, pelicula, dias,
                            tituloEnEdicion.getEstado(), socio, edicion, chkMaterialExtra.isSelected()
                    );
                } else {
                    modelo = new EdicionColeccionista(
                            codigo, pelicula, dias, socio, edicion, chkMaterialExtra.isSelected()
                    );
                }
            }

            if (tituloEnEdicion != null) {
                repository.actualizarTitulo(modelo);
            } else {
                repository.registrarTitulo(modelo);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException | SQLException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación / Persistencia", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}