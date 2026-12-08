package cl.duoc.cineclubretro.model;

public enum TipoEdicion {
    STEELBOOK("STEELBOOK"),
    EDICION_EXTENDIDA("EDICION_EXTENDIDA"),
    BOX_SET("BOX_SET");

    private final String valorSql;

    TipoEdicion(String valorSql) {
        this.valorSql = valorSql;
    }

    public String getValorSql() {
        return valorSql;
    }

    public static TipoEdicion fromSql(String valor) {
        for (TipoEdicion edicion : values()) {
            if (edicion.valorSql.equalsIgnoreCase(valor) || edicion.name().equalsIgnoreCase(valor)) {
                return edicion;
            }
        }
        throw new IllegalArgumentException("Tipo de edicion desconocido: " + valor);
    }

    @Override
    public String toString() {
        return name();
    }
}