package cl.duoc.cineclubretro.model;

import java.util.Objects;

public abstract class TituloArriendo implements Devoluble {
    private int idTitulo;
    private String codigo;
    private String nombrePelicula;
    private int diasArriendo;
    private EstadoArriendo estado;
    private TipoTitulo tipoTitulo;
    private Socio socio;

    protected TituloArriendo(TipoTitulo tipoTitulo) {
        this.tipoTitulo = Objects.requireNonNull(tipoTitulo, "El tipo de titulo es obligatorio.");
        this.estado = EstadoArriendo.RESERVADO;
    }

    protected TituloArriendo(
            int idTitulo,
            String codigo,
            String nombrePelicula,
            int diasArriendo,
            EstadoArriendo estado,
            TipoTitulo tipoTitulo,
            Socio socio
    ) {
        this.idTitulo = idTitulo;
        setCodigo(codigo);
        setNombrePelicula(nombrePelicula);
        setDiasArriendo(diasArriendo);
        this.estado = estado != null ? estado : EstadoArriendo.RESERVADO;
        this.tipoTitulo = Objects.requireNonNull(tipoTitulo, "El tipo de titulo es obligatorio.");
        setSocio(socio);
    }

    public abstract double calcularTarifaTotal();

    // Sobrecarga funcional: aplica un porcentaje de descuento valido (0 a 100) sobre la tarifa total base
    public double calcularTarifaTotal(double porcentajeDescuento) {
        if (Double.isNaN(porcentajeDescuento) || Double.isInfinite(porcentajeDescuento)
                || porcentajeDescuento < 0.0 || porcentajeDescuento > 100.0) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        double tarifaBase = calcularTarifaTotal();
        double montoDescuento = tarifaBase * (porcentajeDescuento / 100.0);
        return Math.max(0.0, tarifaBase - montoDescuento);
    }

    public abstract String getDetalleEspecifico();

    @Override
    public boolean puedeDevolverse() {
        return estado == EstadoArriendo.ARRENDADO || estado == EstadoArriendo.RESERVADO;
    }

    @Override
    public void procesarDevolucion(boolean enviarARevision) {
        if (!puedeDevolverse()) {
            throw new IllegalStateException("Solo se pueden devolver titulos en estado RESERVADO o ARRENDADO.");
        }
        this.estado = enviarARevision ? EstadoArriendo.EN_REVISION : EstadoArriendo.DEVUELTO;
    }

    public int getIdTitulo() {
        return idTitulo;
    }

    public void setIdTitulo(int idTitulo) {
        this.idTitulo = idTitulo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^PEL-[0-9]{3}$")) {
            throw new IllegalArgumentException("El codigo debe seguir el formato PEL-XXX (ej: PEL-001).");
        }
        this.codigo = codigo.trim();
    }

    public String getNombrePelicula() {
        return nombrePelicula;
    }

    public void setNombrePelicula(String nombrePelicula) {
        if (nombrePelicula == null || nombrePelicula.isBlank() || nombrePelicula.trim().length() > 150) {
            throw new IllegalArgumentException("El nombre de la pelicula es obligatorio y no puede superar 150 caracteres.");
        }
        this.nombrePelicula = nombrePelicula.trim();
    }

    public int getDiasArriendo() {
        return diasArriendo;
    }

    public void setDiasArriendo(int diasArriendo) {
        if (diasArriendo < 1 || diasArriendo > 15) {
            throw new IllegalArgumentException("Los dias de arriendo deben estar entre 1 y 15.");
        }
        this.diasArriendo = diasArriendo;
    }

    public EstadoArriendo getEstado() {
        return estado;
    }

    public void setEstado(EstadoArriendo estado) {
        this.estado = Objects.requireNonNull(estado, "El estado es obligatorio.");
    }

    public TipoTitulo getTipoTitulo() {
        return tipoTitulo;
    }

    protected void setTipoTitulo(TipoTitulo tipoTitulo) {
        this.tipoTitulo = Objects.requireNonNull(tipoTitulo, "El tipo de titulo es obligatorio.");
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = Objects.requireNonNull(socio, "Debe asociarse un socio al titulo de arriendo.");
    }

    @Override
    public String toString() {
        return codigo + " - " + nombrePelicula + " [" + estado + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TituloArriendo that)) return false;
        return idTitulo == that.idTitulo && Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idTitulo, codigo);
    }
}