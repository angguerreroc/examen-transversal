package cl.duoc.cineclubretro.model;

public enum TipoTitulo {
    ESTANDAR("ESTANDAR"),
    COLECCIONISTA("COLECCIONISTA");

    private final String valorSql;

    TipoTitulo(String valorSql) {
        this.valorSql = valorSql;
    }

    public String getValorSql() {
        return valorSql;
    }

    public static TipoTitulo fromSql(String valor) {
        for (TipoTitulo tipo : values()) {
            if (tipo.valorSql.equalsIgnoreCase(valor) || tipo.name().equalsIgnoreCase(valor)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de titulo desconocido: " + valor);
    }

    @Override
    public String toString() {
        return name();
    }
}