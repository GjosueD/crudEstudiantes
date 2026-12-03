package logica;

import modelo.Estudiante;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Patrón Strategy — Estrategia Concreta 1 (Por defecto oficial).
 * Calcula el promedio aritmético exacto: (notaP1 + notaP2 + notaP3) / 3 con 2 decimales.
 * Aprueba si el promedio es mayor o igual a 14.00; caso contrario "No aprobado".
 */
public class EstrategiaPromedioSimple implements EstrategiaEvaluacion {

    public static final double NOTA_MINIMA_APROBACION = 14.0;

    @Override
    public String obtenerNombre() {
        return "Promedio Simple";
    }

    @Override
    public String obtenerFormulaDescripcion() {
        return "(notaP1 + notaP2 + notaP3) / 3  |  Aprueba >= 14.00";
    }

    @Override
    public double calcularPromedio(double notaP1, double notaP2, double notaP3) {
        double suma = notaP1 + notaP2 + notaP3;
        return BigDecimal.valueOf(suma / 3.0)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    @Override
    public String determinarResultado(double promedio) {
        return promedio >= NOTA_MINIMA_APROBACION
                ? Estudiante.RESULTADO_APROBADO
                : Estudiante.RESULTADO_NO_APROBADO;
    }
}
