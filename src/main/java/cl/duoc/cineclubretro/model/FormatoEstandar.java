package cl.duoc.cineclubretro.model;

import java.util.Objects;

public class FormatoEstandar extends TituloArriendo {
    private static final double TARIFA_DIA_BASE = 2000.0;
    private static final double RECARGO_DIA_BLU_RAY = 1000.0;
    private static final double RECARGO_DIA_ESTRENO = 1500.0;

    private FormatoPelicula formato;
    private boolean estrenoReciente;

    public FormatoEstandar() {
        super(TipoTitulo.ESTANDAR);
        this.formato = FormatoPelicula.DVD;
    }

    public FormatoEstandar(
            int idTitulo,
            String codigo,
            String nombrePelicula,
            int diasArriendo,
            EstadoArriendo estado,
            Socio socio,
            FormatoPelicula formato,
            boolean estrenoReciente
    ) {
        super(idTitulo, codigo, nombrePelicula, diasArriendo, estado, TipoTitulo.ESTANDAR, socio);
        setFormato(formato);
        this.estrenoReciente = estrenoReciente;
    }

    public FormatoEstandar(
            String codigo,
            String nombrePelicula,
            int diasArriendo,
            Socio socio,
            FormatoPelicula formato,
            boolean estrenoReciente
    ) {
        this(0, codigo, nombrePelicula, diasArriendo, EstadoArriendo.RESERVADO, socio, formato, estrenoReciente);
    }

    @Override
    public double calcularTarifaTotal() {
        double tarifaDiaria = TARIFA_DIA_BASE;
        if (formato == FormatoPelicula.BLU_RAY) {
            tarifaDiaria += RECARGO_DIA_BLU_RAY;
        }
        if (estrenoReciente) {
            tarifaDiaria += RECARGO_DIA_ESTRENO;
        }
        return tarifaDiaria * getDiasArriendo();
    }

    @Override
    public String getDetalleEspecifico() {
        return formato.name() + (estrenoReciente ? " (Estreno reciente)" : " (Catálogo)");
    }

    @Override
    public String generarReciboDevolucion(boolean atrasado) {
        return "RECIBO DEVOLUCIÓN - FORMATO ESTÁNDAR\n"
                + "Código: " + getCodigo() + "\n"
                + "Película: " + getNombrePelicula() + "\n"
                + "Socio: " + (getSocio() != null ? getSocio().getNombreCompleto() : "N/A") + "\n"
                + "Detalle: " + getDetalleEspecifico() + "\n"
                + "Días de arriendo: " + getDiasArriendo() + "\n"
                + "Estado actual: " + getEstado() + "\n"
                + "Entrega con atraso: " + (atrasado ? "SÍ" : "NO") + "\n"
                + "Total calculado: $" + String.format("%.0f", calcularTarifaTotal());
    }

    public FormatoPelicula getFormato() {
        return formato;
    }

    public void setFormato(FormatoPelicula formato) {
        this.formato = Objects.requireNonNull(formato, "El formato es obligatorio.");
    }

    public boolean isEstrenoReciente() {
        return estrenoReciente;
    }

    public void setEstrenoReciente(boolean estrenoReciente) {
        this.estrenoReciente = estrenoReciente;
    }
}