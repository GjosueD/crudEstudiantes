package logica;

/**
 * Patrón de Comportamiento: Observer — Rol Sujeto (Subject).
 * Capa: Logica.
 */
public interface SujetoEstudiantes {

    void suscribir(ObservadorEstudiantes observador);

    void desuscribir(ObservadorEstudiantes observador);

    int contarObservadores();
}
