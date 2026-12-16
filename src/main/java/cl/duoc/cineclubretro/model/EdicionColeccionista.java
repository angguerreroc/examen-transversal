package cl.duoc.cineclubretro.model;

import java.util.Objects;

public class EdicionColeccionista extends TituloArriendo {
    private static final double TARIFA_DIA_BASE = 3500.0;
    private static final double RECARGO_DIA_BOX_SET = 2000.0;
    private static final double RECARGO_DIA_EDICION_ESPECIAL = 1000.0;
    private static final double RECARGO_MATERIAL_EXTRA = 1500.0;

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
        double recargoDiaEdicion = (tipoEdicion == TipoEdicion.BOX_SET)
                ? RECARGO_DIA_BOX_SET
                : RECARGO_DIA_EDICION_ESPECIAL;
        double subtotalDias = (TARIFA_DIA_BASE + recargoDiaEdicion) * getDiasArriendo();
        double extra = materialExtra ? RECARGO_MATERIAL_EXTRA : 0.0;
        return subtotalDias + extra;
    }

    @Override
    public String getDetalleEspecifico() {
        return tipoEdicion.name() + (materialExtra ? " + Material extra" : "");
    }

    @Override
    public String generarReciboDevolucion(boolean atrasado) {
        return "RECIBO DEVOLUCIÓN - EDICIÓN COLECCIONISTA\n"
                + "Código: " + getCodigo() + "\n"
                + "Película: " + getNombrePelicula() + "\n"
                + "Socio: " + (getSocio() != null ? getSocio().getNombreCompleto() : "N/A") + "\n"
                + "Detalle: " + getDetalleEspecifico() + "\n"
                + "Días de arriendo: " + getDiasArriendo() + "\n"
                + "Estado actual: " + getEstado() + "\n"
                + "Entrega con atraso: " + (atrasado ? "SÍ" : "NO") + "\n"
                + "Total calculado: $" + String.format("%.0f", calcularTarifaTotal());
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