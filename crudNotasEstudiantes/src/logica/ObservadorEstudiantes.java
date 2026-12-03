package logica;

import modelo.Estudiante;

/**
 * Patrón de Comportamiento: Observer — Rol Observador (Observer).
 * Capa: Logica.
 */
public interface ObservadorEstudiantes {

    String EVENTO_CREADO = "CREADO";
    String EVENTO_ACTUALIZADO = "ACTUALIZADO";
    String EVENTO_ELIMINADO = "ELIMINADO";
    String EVENTO_ESTRATEGIA = "ESTRATEGIA_CAMBIADA";

    void alCambiarEstudiantes(String tipoEvento, Estudiante afectado);
}
