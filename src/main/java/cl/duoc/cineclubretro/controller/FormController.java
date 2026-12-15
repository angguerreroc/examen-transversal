package cl.duoc.cineclubretro.controller;

import cl.duoc.cineclubretro.model.EdicionColeccionista;
import cl.duoc.cineclubretro.model.EstadoArriendo;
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
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FormController {

    private static final int MAX_CODIGO_PELICULA = 200;

    @FXML private Label lblTituloFormulario;
    @FXML private Label lblSubtituloFormulario;

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<CineClubRepository.CatalogoItem> cmbCatalogo;
    @FXML private TextField txtPelicula;
    @FXML private TextField txtDias;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private ComboBox<TipoTitulo> cmbTipoTitulo;

    @FXML private VBox panelEstandar;
    @FXML private ComboBox<FormatoPelicula> cmbFormato;
    @FXML private CheckBox chkEstrenoReciente;

    @FXML private VBox panelColeccionista;
    @FXML private ComboBox<TipoEdicion> cmbTipoEdicion;
    @FXML private CheckBox chkMaterialExtra;

    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private CineClubRepository repository;
    private TituloArriendo tituloEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipoTitulo.setItems(FXCollections.observableArrayList(TipoTitulo.values()));
        cmbFormato.setItems(FXCollections.observableArrayList(FormatoPelicula.values()));
        cmbTipoEdicion.setItems(FXCollections.observableArrayList(TipoEdicion.values()));

        cmbTipoTitulo.valueProperty().addListener((obs, anterior, nuevoTipo) -> {
            if (nuevoTipo != null) {
                actualizarCamposPorTipo(nuevoTipo);
            }
        });

        cmbTipoTitulo.setValue(TipoTitulo.ESTANDAR);
        cmbFormato.setValue(FormatoPelicula.DVD);
        cmbTipoEdicion.setValue(TipoEdicion.STEELBOOK);
        actualizarCamposPorTipo(TipoTitulo.ESTANDAR);
    }

    public void configurar(CineClubRepository repository, TituloArriendo tituloEditar) {
        this.repository = repository;
        this.tituloEditar = tituloEditar;
        actualizarEncabezado(tituloEditar != null);
        cargarSocios();
        cargarCatalogo();

        if (tituloEditar != null) {
            cargarDatosEdicion(tituloEditar);
        } else {
            generarCodigoAutomatico();
        }
    }

    private void actualizarEncabezado(boolean esEdicion) {
        if (lblTituloFormulario != null) {
            lblTituloFormulario.setText(esEdicion ? "Editar Arriendo" : "Registrar Arriendo");
        }
        if (lblSubtituloFormulario != null) {
            lblSubtituloFormulario.setText(esEdicion
                    ? "Modifica los datos permitidos del arriendo seleccionado"
                    : "Completa los datos del título y asocia un socio");
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void generarCodigoAutomatico() {
        if (txtCodigo == null || repository == null) {
            return;
        }
        try {
            Set<String> usados = new HashSet<>();
            int maxNumero = 0;

            for (TituloArriendo t : repository.obtenerTodosLosTitulos()) {
                String cod = t.getCodigo();
                if (cod != null) {
                    String limpio = cod.trim().toUpperCase();
                    usados.add(limpio);
                    if (limpio.matches("^PEL-[0-9]{3}$")) {
                        int num = Integer.parseInt(limpio.substring(4));
                        if (num > maxNumero) {
                            maxNumero = num;
                        }
                    }
                }
            }

            int siguiente = maxNumero + 1;
            String candidato = null;

            for (int i = siguiente; i <= MAX_CODIGO_PELICULA; i++) {
                String posible = String.format("PEL-%03d", i);
                if (!usados.contains(posible)) {
                    candidato = posible;
                    break;
                }
            }

            if (candidato == null) {
                for (int i = 1; i <= MAX_CODIGO_PELICULA; i++) {
                    String posible = String.format("PEL-%03d", i);
                    if (!usados.contains(posible)) {
                        candidato = posible;
                        break;
                    }
                }
            }

            if (candidato == null) {
                mostrarAlerta(Alert.AlertType.WARNING, "Límite de códigos",
                        "Se alcanzó el máximo de " + MAX_CODIGO_PELICULA + " códigos automáticos (PEL-001 a PEL-200).");
                txtCodigo.setDisable(false);
                return;
            }

            txtCodigo.setText(candidato);
            txtCodigo.setDisable(true);
        } catch (SQLException e) {
            txtCodigo.setDisable(false);
            mostrarAlerta(Alert.AlertType.WARNING, "Código automático",
                    "No se pudo generar el código automáticamente, ingrésalo manualmente: " + e.getMessage());
        }
    }

    private void cargarSocios() {
        if (cmbSocio == null || repository == null) {
            return;
        }
        try {
            List<Socio> socios = repository.obtenerSocios();
            cmbSocio.setItems(FXCollections.observableArrayList(socios));
            cmbSocio.setConverter(new StringConverter<>() {
                @Override
                public String toString(Socio socio) {
                    return socio == null ? "" : socio.getNombreCompleto() + " (" + socio.getRut() + ")";
                }

                @Override
                public Socio fromString(String string) {
                    return null;
                }
            });
            if (!socios.isEmpty()) {
                cmbSocio.setValue(socios.get(0));
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Socios", "No se pudieron cargar los socios: " + e.getMessage());
        }
    }

    private void cargarCatalogo() {
        if (cmbCatalogo == null || repository == null) {
            return;
        }
        try {
            List<CineClubRepository.CatalogoItem> items = repository.obtenerCatalogoPeliculas();
            cmbCatalogo.setItems(FXCollections.observableArrayList(items));
            cmbCatalogo.setConverter(new StringConverter<>() {
                @Override
                public String toString(CineClubRepository.CatalogoItem item) {
                    return item == null ? "" : item.nombrePelicula();
                }

                @Override
                public CineClubRepository.CatalogoItem fromString(String string) {
                    return null;
                }
            });

            cmbCatalogo.valueProperty().addListener((obs, anterior, seleccionado) -> {
                if (seleccionado != null) {
                    if (txtPelicula != null) {
                        txtPelicula.setText(seleccionado.nombrePelicula());
                    }
                    aplicarSugerenciaCatalogo(seleccionado);
                }
            });
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Catálogo", "No se pudo cargar el catálogo: " + e.getMessage());
        }
    }

    private void aplicarSugerenciaCatalogo(CineClubRepository.CatalogoItem item) {
        if (item == null || cmbTipoTitulo == null) {
            return;
        }
        String tipoUpper = item.tipoSugerido() == null ? "" : item.tipoSugerido().trim().toUpperCase();
        String detalleUpper = item.detalleSugerido() == null ? "" : item.detalleSugerido().trim().toUpperCase();

        if ("COLECCIONISTA".equals(tipoUpper)) {
            cmbTipoTitulo.setValue(TipoTitulo.COLECCIONISTA);
            if (cmbTipoEdicion != null) {
                if (detalleUpper.contains("STEELBOOK")) {
                    cmbTipoEdicion.setValue(TipoEdicion.STEELBOOK);
                } else if (detalleUpper.contains("EXTENDIDA")) {
                    cmbTipoEdicion.setValue(TipoEdicion.EDICION_EXTENDIDA);
                } else if (detalleUpper.contains("BOX")) {
                    cmbTipoEdicion.setValue(TipoEdicion.BOX_SET);
                }
            }
        } else {
            cmbTipoTitulo.setValue(TipoTitulo.ESTANDAR);
            if (cmbFormato != null) {
                if (detalleUpper.contains("BLU")) {
                    cmbFormato.setValue(FormatoPelicula.BLU_RAY);
                } else {
                    cmbFormato.setValue(FormatoPelicula.DVD);
                }
            }
        }
    }

    private void actualizarCamposPorTipo(TipoTitulo tipo) {
        boolean esEstandar = (tipo == TipoTitulo.ESTANDAR);
        if (panelEstandar != null) {
            panelEstandar.setVisible(esEstandar);
            panelEstandar.setManaged(esEstandar);
        }
        if (panelColeccionista != null) {
            panelColeccionista.setVisible(!esEstandar);
            panelColeccionista.setManaged(!esEstandar);
        }
    }

    private void cargarDatosEdicion(TituloArriendo titulo) {
        txtCodigo.setText(titulo.getCodigo());
        txtCodigo.setDisable(true);
        if (cmbCatalogo != null) {
            cmbCatalogo.setDisable(true);
        }
        txtPelicula.setText(titulo.getNombrePelicula());
        txtDias.setText(String.valueOf(titulo.getDiasArriendo()));
        cmbSocio.setValue(titulo.getSocio());
        cmbTipoTitulo.setValue(titulo.getTipoTitulo());
        cmbTipoTitulo.setDisable(true);
        actualizarCamposPorTipo(titulo.getTipoTitulo());

        if (titulo instanceof FormatoEstandar estandar) {
            cmbFormato.setValue(estandar.getFormato());
            chkEstrenoReciente.setSelected(estandar.isEstrenoReciente());
        } else if (titulo instanceof EdicionColeccionista coleccionista) {
            cmbTipoEdicion.setValue(coleccionista.getTipoEdicion());
            chkMaterialExtra.setSelected(coleccionista.isMaterialExtra());
        }
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
            String pelicula = txtPelicula.getText() == null ? "" : txtPelicula.getText().trim();
            String diasTexto = txtDias.getText() == null ? "" : txtDias.getText().trim();
            Socio socio = cmbSocio.getValue();
            TipoTitulo tipo = cmbTipoTitulo.getValue();

            if (!codigo.matches("^PEL-[0-9]{3}$")) {
                throw new IllegalArgumentException("El código debe tener el formato PEL-001.");
            }
            if (pelicula.isEmpty()) {
                throw new IllegalArgumentException("Debes indicar o seleccionar el nombre de la película.");
            }
            int dias;
            try {
                dias = Integer.parseInt(diasTexto);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Los días de arriendo deben ser un número entero.");
            }
            if (dias < 1 || dias > 15) {
                throw new IllegalArgumentException("Los días de arriendo deben estar entre 1 y 15.");
            }
            if (socio == null) {
                throw new IllegalArgumentException("Debes seleccionar un socio.");
            }
            if (tipo == null) {
                throw new IllegalArgumentException("Debes seleccionar un tipo de título.");
            }

            TituloArriendo entidad;
            if (tipo == TipoTitulo.ESTANDAR) {
                FormatoEstandar estandar = new FormatoEstandar();
                estandar.setFormato(cmbFormato.getValue());
                estandar.setEstrenoReciente(chkEstrenoReciente.isSelected());
                entidad = estandar;
            } else {
                EdicionColeccionista coleccionista = new EdicionColeccionista();
                coleccionista.setTipoEdicion(cmbTipoEdicion.getValue());
                coleccionista.setMaterialExtra(chkMaterialExtra.isSelected());
                entidad = coleccionista;
            }

            entidad.setCodigo(codigo);
            entidad.setNombrePelicula(pelicula);
            entidad.setDiasArriendo(dias);
            entidad.setEstado(tituloEditar != null ? tituloEditar.getEstado() : EstadoArriendo.RESERVADO);
            entidad.setSocio(socio);

            if (tituloEditar == null) {
                repository.registrarTitulo(entidad);
            } else {
                entidad.setIdTitulo(tituloEditar.getIdTitulo());
                repository.actualizarTitulo(entidad);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        if (btnCancelar != null && btnCancelar.getScene() != null && btnCancelar.getScene().getWindow() instanceof Stage stage) {
            stage.close();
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