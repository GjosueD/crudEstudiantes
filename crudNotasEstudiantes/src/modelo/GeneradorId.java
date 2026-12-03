package modelo;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generador automático de identificadores únicos con formato "L00XXXXXX" (L00 + 6 dígitos).
 * Ejemplos: L00000001, L00000002, L00000010.
 * Nunca reutiliza identificadores previamente entregados durante la sesión.
 */
public final class GeneradorId {

    private static final int LIMITE_MAXIMO = 999999;
    private static final AtomicInteger contador = new AtomicInteger(0);

    private GeneradorId() {
    }

    /**
     * Genera y devuelve el siguiente identificador consecutivo en formato L00XXXXXX.
     *
     * @return Identificador generado (ej. "L00000001").
     */
    public static synchronized String siguiente() {
        int numero = contador.incrementAndGet();
        if (numero > LIMITE_MAXIMO) {
            throw new IllegalStateException("Se ha superado el límite máximo de IDs disponibles (L00999999).");
        }
        return String.format("L00%06d", numero);
    }

    /**
     * Previsualiza el identificador a cierta distancia del contador actual sin incrementarlo.
     *
     * @param desplazamiento Distancia positiva desde el contador actual (1 = inmediato siguiente).
     * @return Identificador previsto en formato L00XXXXXX.
     */
    public static synchronized String previsualizarConDesplazamiento(int desplazamiento) {
        int salto = Math.max(1, desplazamiento);
        int proximo = contador.get() + salto;
        if (proximo > LIMITE_MAXIMO) {
            throw new IllegalStateException("Se ha superado el límite máximo de IDs disponibles (L00999999).");
        }
        return String.format("L00%06d", proximo);
    }

    /**
     * Devuelve el próximo identificador consecutivo sin avanzar el contador interno.
     */
    public static synchronized String previsualizarSiguiente() {
        return previsualizarConDesplazamiento(1);
    }

    /**
     * Reinicia el contador interno (uso exclusivo para pruebas automatizadas).
     */
    public static synchronized void reiniciarParaPruebas() {
        contador.set(0);
    }
}
