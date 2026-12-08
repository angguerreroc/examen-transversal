package cl.duoc.cineclubretro.model;

import java.util.Objects;

public class EdicionColeccionista extends TituloArriendo {
    private static final double TARIFA_DIA_COLECCIONISTA = 2800.0;
    private static final double RECARGO_MATERIAL_EXTRA = 1200.0;

    private TipoEdicion tipoEdicion;
    private boolean materialExtra;

    public EdicionColeccionista() {
        super(TipoTitulo.COLECCIONISTA);
        this.tipoEdicion = TipoEdicion.STEELBOOK;
    }

    public EdicionColeccionista(
            int idTitulo,
            String codigo,
            String nombrePelicula,
            int diasArriendo,
            EstadoArriendo estado,
            Socio socio,
            TipoEdicion tipoEdicion,
            boolean materialExtra
    ) {
        super(idTitulo, codigo, nombrePelicula, diasArriendo, estado, TipoTitulo.COLECCIONISTA, socio);
        setTipoEdicion(tipoEdicion);
        this.materialExtra = materialExtra;
    }

    public EdicionColeccionista(
            String codigo,
            String nombrePelicula,
            int diasArriendo,
            Socio socio,
            TipoEdicion tipoEdicion,
            boolean materialExtra
    ) {
        this(0, codigo, nombrePelicula, diasArriendo, EstadoArriendo.RESERVADO, socio, tipoEdicion, materialExtra);
    }

    @Override
    public double calcularTarifaTotal() {
        double base = TARIFA_DIA_COLECCIONISTA * getDiasArriendo();
        return base + (materialExtra ? RECARGO_MATERIAL_EXTRA : 0.0);
    }

    @Override
    public String getDetalleEspecifico() {
        return tipoEdicion.name() + (materialExtra ? " + Material extra" : "");
    }

    public TipoEdicion getTipoEdicion() {
        return tipoEdicion;
    }

    public void setTipoEdicion(TipoEdicion tipoEdicion) {
        this.tipoEdicion = Objects.requireNonNull(tipoEdicion, "El tipo de edicion es obligatorio.");
    }

    public boolean isMaterialExtra() {
        return materialExtra;
    }

    public void setMaterialExtra(boolean materialExtra) {
        this.materialExtra = materialExtra;
    }
}