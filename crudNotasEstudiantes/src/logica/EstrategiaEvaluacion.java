package logica;

/**
 * Patrón de Comportamiento: Strategy — Interfaz Estrategia (Strategy).
 * Capa: Logica.
 * Define el contrato común para los algoritmos intercambiables de cálculo de promedio
 * (a 2 decimales) y determinación de aprobación ("Aprobado" vs "No aprobado").
 */
public interface EstrategiaEvaluacion {

    /**
     * Nombre legible de la estrategia para mostrar en la interfaz y reportes.
     */
    String obtenerNombre();

    /**
     * Explicación de la fórmula aplicada por esta estrategia.
     */
    String obtenerFormulaDescripcion();

    /**
     * Calcula el promedio redondeado a 2 decimales a partir de las 3 notas parciales (0 a 20).
     */
    double calcularPromedio(double notaP1, double notaP2, double notaP3);

    /**
     * Determina el estado académico ("Aprobado" si promedio >= 14, "No aprobado" en caso contrario).
     */
    String determinarResultado(double promedio);
}
