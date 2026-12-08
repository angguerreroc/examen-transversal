package cl.duoc.cineclubretro.model;

import java.util.Objects;

public class FormatoEstandar extends TituloArriendo {
    private static final double TARIFA_DIA_ESTANDAR = 1500.0;
    private static final double RECARGO_ESTRENO_POR_DIA = 500.0;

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
        double tarifaDiaria = TARIFA_DIA_ESTANDAR + (estrenoReciente ? RECARGO_ESTRENO_POR_DIA : 0.0);
        return tarifaDiaria * getDiasArriendo();
    }

    @Override
    public String getDetalleEspecifico() {
        return formato.name() + (estrenoReciente ? " (Estreno reciente)" : " (Catálogo)");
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