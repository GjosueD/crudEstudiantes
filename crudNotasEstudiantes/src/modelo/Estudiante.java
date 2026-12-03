package modelo;

import java.util.Objects;

/**
 * Entidad de dominio Estudiante.
 * Capa: Modelo.
 * Contiene los datos personales, correo institucional, calificaciones de tres parciales
 * (notaP1, notaP2, notaP3) y los campos calculados internamente (promedio y resultado),
 * los cuales son determinados por la estrategia de evaluación activa en la capa lógica.
 */
public class Estudiante {

    public static final String RESULTADO_APROBADO = "Aprobado";
    public static final String RESULTADO_NO_APROBADO = "No aprobado";

    private String id;
    private String apellidos;
    private String nombres;
    private int edad;
    private String email;
    private double notaP1;
    private double notaP2;
    private double notaP3;
    private double promedio;
    private String resultado;

    public Estudiante(
            String id,
            String apellidos,
            String nombres,
            int edad,
            String email,
            double notaP1,
            double notaP2,
            double notaP3) {
        this.id = id != null ? id.trim().toUpperCase() : null;
        this.apellidos = apellidos != null ? apellidos.trim() : null;
        this.nombres = nombres != null ? nombres.trim() : null;
        this.edad = edad;
        this.email = email != null ? email.trim() : null;
        this.notaP1 = notaP1;
        this.notaP2 = notaP2;
        this.notaP3 = notaP3;
        this.promedio = 0.0;
        this.resultado = RESULTADO_NO_APROBADO;
    }

    /**
     * Crea una copia defensiva del estudiante para preservar el encapsulamiento del repositorio.
     *
     * @param otro Instancia origen.
     */
    public Estudiante(Estudiante otro) {
        this(
                otro.id,
                otro.apellidos,
                otro.nombres,
                otro.edad,
                otro.email,
                otro.notaP1,
                otro.notaP2,
                otro.notaP3
        );
        this.promedio = otro.promedio;
        this.resultado = otro.resultado;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id != null ? id.trim().toUpperCase() : null;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos != null ? apellidos.trim() : null;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres != null ? nombres.trim() : null;
    }

    public String getNombreCompleto() {
        return (apellidos != null ? apellidos : "") + " " + (nombres != null ? nombres : "");
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim() : null;
    }

    public double getNotaP1() {
        return notaP1;
    }

    public void setNotaP1(double notaP1) {
        this.notaP1 = notaP1;
    }

    public double getNotaP2() {
        return notaP2;
    }

    public void setNotaP2(double notaP2) {
        this.notaP2 = notaP2;
    }

    public double getNotaP3() {
        return notaP3;
    }

    public void setNotaP3(double notaP3) {
        this.notaP3 = notaP3;
    }

    public double getPromedio() {
        return promedio;
    }

    /**
     * Asignado internamente por la capa lógica a través de EstrategiaEvaluacion.
     */
    public void actualizarEvaluacionInterna(double promedioCalculado, String resultadoCalculado) {
        this.promedio = promedioCalculado;
        this.resultado = resultadoCalculado;
    }

    public String getResultado() {
        return resultado;
    }

    public boolean estaAprobado() {
        return RESULTADO_APROBADO.equalsIgnoreCase(resultado);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Estudiante that = (Estudiante) o;
        return edad == that.edad
                && Double.compare(notaP1, that.notaP1) == 0
                && Double.compare(notaP2, that.notaP2) == 0
                && Double.compare(notaP3, that.notaP3) == 0
                && Double.compare(promedio, that.promedio) == 0
                && Objects.equals(id, that.id)
                && Objects.equals(apellidos, that.apellidos)
                && Objects.equals(nombres, that.nombres)
                && Objects.equals(email, that.email)
                && Objects.equals(resultado, that.resultado);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, apellidos, nombres, edad, email, notaP1, notaP2, notaP3, promedio, resultado);
    }

    @Override
    public String toString() {
        return String.format(
                "Estudiante{id='%s', apellidos='%s', nombres='%s', edad=%d, email='%s', P1=%.2f, P2=%.2f, P3=%.2f, promedio=%.2f, resultado='%s'}",
                id, apellidos, nombres, edad, email, notaP1, notaP2, notaP3, promedio, resultado
        );
    }
}
