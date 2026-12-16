package cl.duoc.cineclubretro.model;

import java.util.Objects;

public class Socio {
    private int idSocio;
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Socio() {
    }

    public Socio(int idSocio, String rut, String nombreCompleto, String telefono) {
        this.idSocio = idSocio;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public Socio(String rut, String nombreCompleto, String telefono) {
        this(0, rut, nombreCompleto, telefono);
    }

    public int getIdSocio() {
        return idSocio;
    }

    public void setIdSocio(int idSocio) {
        this.idSocio = idSocio;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank() || rut.trim().length() > 12) {
            throw new IllegalArgumentException("El RUT es obligatorio y no puede superar 12 caracteres.");
        }
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank() || nombreCompleto.trim().length() > 120) {
            throw new IllegalArgumentException("El nombre completo es obligatorio y no puede superar 120 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null) {
            throw new IllegalArgumentException("El telefono es obligatorio.");
        }
        String limpio = telefono.trim();
        if (!limpio.matches("\\d{9}")) {
            throw new IllegalArgumentException("El telefono debe contener exactamente 9 digitos numericos.");
        }
        this.telefono = limpio;
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Socio socio)) return false;
        return idSocio == socio.idSocio && Objects.equals(rut, socio.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSocio, rut);
    }
}