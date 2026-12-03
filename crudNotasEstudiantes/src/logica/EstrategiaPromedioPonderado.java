package logica;

import java.math.BigDecimal;
import java.math.RoundingMode;

import modelo.Estudiante;

/**
 * Patrón Strategy — Estrategia Concreta 2 (Ponderación progresiva).
 * Aprueba si el promedio es mayor o igual a 14.00; caso contrario "No aprobado".
 */
public class EstrategiaPromedioPonderado implements EstrategiaEvaluacion {

    @Override
    public String obtenerNombre() {
        return "Promedio Ponderado (33.34-33.33-33.33)";
    }

    @Override
    public String obtenerFormulaDescripcion() {
        return "(P1 * 0.3334) + (P2 * 0.3333) + (P3 * 0.3333)  |  Aprueba >= 14.00";
    }

    @Override
    public double calcularPromedio(double notaP1, double notaP2, double notaP3) {
        double ponderado = (notaP1 * 0.3334) + (notaP2 * 0.3333) + (notaP3 * 0.3333);
        return BigDecimal.valueOf(ponderado)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    @Override
    public String determinarResultado(double promedio) {
        return promedio >= EstrategiaPromedioSimple.NOTA_MINIMA_APROBACION
                ? Estudiante.RESULTADO_APROBADO
                : Estudiante.RESULTADO_NO_APROBADO;
    }
}
