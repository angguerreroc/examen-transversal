package cl.duoc.cineclubretro.model;

public enum FormatoPelicula {
    DVD("DVD"),
    BLU_RAY("BLU_RAY");

    private final String valorSql;

    FormatoPelicula(String valorSql) {
        this.valorSql = valorSql;
    }

    public String getValorSql() {
        return valorSql;
    }

    public static FormatoPelicula fromSql(String valor) {
        for (FormatoPelicula formato : values()) {
            if (formato.valorSql.equalsIgnoreCase(valor) || formato.name().equalsIgnoreCase(valor)) {
                return formato;
            }
        }
        throw new IllegalArgumentException("Formato de pelicula desconocido: " + valor);
    }

    @Override
    public String toString() {
        return name();
    }
}