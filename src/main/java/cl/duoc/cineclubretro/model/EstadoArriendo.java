package cl.duoc.cineclubretro.model;

public enum EstadoArriendo {
    RESERVADO("Reservado"),
    ARRENDADO("Arrendado"),
    EN_REVISION("En revision"),
    DEVUELTO("Devuelto");

    private final String etiquetaSql;

    EstadoArriendo(String etiquetaSql) {
        this.etiquetaSql = etiquetaSql;
    }

    public String getEtiquetaSql() {
        return etiquetaSql;
    }

    public static EstadoArriendo fromSql(String valor) {
        for (EstadoArriendo estado : values()) {
            if (estado.etiquetaSql.equalsIgnoreCase(valor) || estado.name().equalsIgnoreCase(valor)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de arriendo desconocido: " + valor);
    }

    @Override
    public String toString() {
        return etiquetaSql;
    }
}