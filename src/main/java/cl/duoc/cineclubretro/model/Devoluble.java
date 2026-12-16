package cl.duoc.cineclubretro.model;

public interface Devoluble {
    void procesarDevolucion(boolean enviarARevision);
    boolean puedeDevolverse();
    String generarReciboDevolucion(boolean atrasado);
}