package logica;

import datos.EstudianteRepositorio;
import modelo.Estudiante;
import modelo.GeneradorId;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Servicio central de Lógica de Negocio.
 * Capa: Logica.
 *
 * Cumple dos roles de patrones de comportamiento GoF:
 * 1. CONTEXTO (Context) del patrón Strategy: mantiene una referencia a {@link EstrategiaEvaluacion}
 *    para calcular internamente el promedio (2 decimales) y el resultado ("Aprobado" / "No aprobado"),
 *    permitiendo intercambiar el algoritmo de evaluación en tiempo de ejecución.
 * 2. SUJETO CONCRETO (ConcreteSubject) del patrón Observer: implementa {@link SujetoEstudiantes}
 *    y notifica automáticamente a todas las vistas suscritas ante cambios en los registros o estrategia.
 */
public class EstudianteServicio implements SujetoEstudiantes {

    private static final Pattern PATRON_ID = Pattern.compile("^L00\\d{6}$");
    private static final Pattern PATRON_EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+$");

    private final EstudianteRepositorio repositorio;
    private EstrategiaEvaluacion estrategiaEvaluacion;
    private final List<ObservadorEstudiantes> observadores = new ArrayList<>();

    public EstudianteServicio(EstudianteRepositorio repositorio, EstrategiaEvaluacion estrategiaInicial) {
        if (repositorio == null) {
            throw new IllegalArgumentException("El repositorio de estudiantes no puede ser nulo.");
        }
        if (estrategiaInicial == null) {
            throw new IllegalArgumentException("La estrategia de evaluación inicial no puede ser nula.");
        }
        this.repositorio = repositorio;
        this.estrategiaEvaluacion = estrategiaInicial;
    }

    // ==========================================
    // PATRÓN STRATEGY: Gestión y recálculo dinámico
    // ==========================================

    public EstrategiaEvaluacion getEstrategiaEvaluacion() {
        return estrategiaEvaluacion;
    }

    /**
     * Cambia el algoritmo de evaluación en tiempo de ejecución, recalcula internamente el
     * promedio y estado de todos los estudiantes registrados y notifica a los observadores.
     */
    public void cambiarEstrategiaEvaluacion(EstrategiaEvaluacion nuevaEstrategia) {
        if (nuevaEstrategia == null) {
            throw new IllegalArgumentException("La estrategia de evaluación no puede ser nula.");
        }
        this.estrategiaEvaluacion = nuevaEstrategia;
        for (Estudiante e : repositorio.listar()) {
            aplicarEvaluacionInterna(e);
            repositorio.actualizar(e);
        }
        notificar(ObservadorEstudiantes.EVENTO_ESTRATEGIA, null);
    }

    /**
     * Permite a la presentación previsualizar en campos bloqueados (no editables)
     * el promedio y resultado según las notas ingresadas sin duplicar lógica en la GUI.
     */
    public double calcularPromedioPrevia(double notaP1, double notaP2, double notaP3) {
        validarNotas(notaP1, notaP2, notaP3);
        return estrategiaEvaluacion.calcularPromedio(notaP1, notaP2, notaP3);
    }

    public String determinarResultadoPrevio(double promedio) {
        return estrategiaEvaluacion.determinarResultado(promedio);
    }

    private void aplicarEvaluacionInterna(Estudiante estudiante) {
        double prom = estrategiaEvaluacion.calcularPromedio(
                estudiante.getNotaP1(),
                estudiante.getNotaP2(),
                estudiante.getNotaP3()
        );
        String res = estrategiaEvaluacion.determinarResultado(prom);
        estudiante.actualizarEvaluacionInterna(prom, res);
    }

    // ==========================================
    // PATRÓN OBSERVER: Implementación de SujetoEstudiantes
    // ==========================================

    @Override
    public void suscribir(ObservadorEstudiantes observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    @Override
    public void desuscribir(ObservadorEstudiantes observador) {
        observadores.remove(observador);
    }

    @Override
    public int contarObservadores() {
        return observadores.size();
    }

    private void notificar(String tipoEvento, Estudiante afectado) {
        for (ObservadorEstudiantes obs : new ArrayList<>(observadores)) {
            obs.alCambiarEstudiantes(tipoEvento, afectado);
        }
    }

    // ==========================================
    // GENERACIÓN Y VALIDACIÓN DE IDENTIFICADORES Y REGLAS
    // ==========================================

    public String previsualizarSiguienteId() {
        int salto = 1;
        while (true) {
            String candidato = GeneradorId.previsualizarConDesplazamiento(salto);
            if (repositorio.buscarPorId(candidato) == null) {
                return candidato;
            }
            salto++;
        }
    }

    private String generarSiguienteIdLibre() {
        String candidato;
        do {
            candidato = GeneradorId.siguiente();
        } while (repositorio.buscarPorId(candidato) != null);
        return candidato;
    }

    public void validarNotas(double notaP1, double notaP2, double notaP3) {
        validarNotaIndividual("Nota P1", notaP1);
        validarNotaIndividual("Nota P2", notaP2);
        validarNotaIndividual("Nota P3", notaP3);
    }

    private void validarNotaIndividual(String etiqueta, double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0.0 || valor > 20.0) {
            throw new IllegalArgumentException(etiqueta + " es obligatoria y debe estar entre 0 y 20.");
        }
    }

    public void validarCamposObligatorios(
            String apellidos,
            String nombres,
            int edad,
            String email,
            double notaP1,
            double notaP2,
            double notaP3) {
        if (apellidos == null || apellidos.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo apellidos es obligatorio.");
        }
        if (nombres == null || nombres.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo nombres es obligatorio.");
        }
        if (edad < 18 || edad > 60) {
            throw new IllegalArgumentException("La edad debe encontrarse entre 18 y 60 años.");
        }
        if (email == null || email.trim().isEmpty() || !PATRON_EMAIL.matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("El email es obligatorio y debe tener formato válido (usuario@dominio).");
        }
        validarNotas(notaP1, notaP2, notaP3);
    }

    private String normalizarYValidarId(String id, boolean esNuevo) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID es obligatorio y debe tener formato L00XXXXXX (ej: L00000001).");
        }
        String limpio = id.trim().toUpperCase();
        if (!PATRON_ID.matcher(limpio).matches() || "L00000000".equals(limpio)) {
            throw new IllegalArgumentException("El ID debe cumplir con el formato L00XXXXXX (ej: L00000001).");
        }
        if (esNuevo && repositorio.buscarPorId(limpio) != null) {
            throw new IllegalArgumentException("Ya existe un estudiante registrado con el ID: " + limpio);
        }
        return limpio;
    }

    // ==========================================
    // OPERACIONES CRUD CON CÁLCULO INTERNO
    // ==========================================

    /**
     * Registra un estudiante permitiendo ID manual (formato L00XXXXXX) o automático si idOpcional está vacío.
     * Calcula internamente promedio (2 decimales) y resultado ("Aprobado" / "No aprobado").
     */
    public Estudiante registrarNuevo(
            String idOpcional,
            String apellidos,
            String nombres,
            int edad,
            String email,
            double notaP1,
            double notaP2,
            double notaP3) {
        validarCamposObligatorios(apellidos, nombres, edad, email, notaP1, notaP2, notaP3);

        String idFinal = (idOpcional == null || idOpcional.trim().isEmpty())
                ? generarSiguienteIdLibre()
                : normalizarYValidarId(idOpcional, true);

        Estudiante nuevo = new Estudiante(
                idFinal,
                apellidos.trim(),
                nombres.trim(),
                edad,
                email.trim(),
                redondear2Decimales(notaP1),
                redondear2Decimales(notaP2),
                redondear2Decimales(notaP3)
        );
        aplicarEvaluacionInterna(nuevo);
        repositorio.guardar(nuevo);
        notificar(ObservadorEstudiantes.EVENTO_CREADO, nuevo);
        return nuevo;
    }

    /**
     * Registra una instancia de Estudiante aplicando todas las validaciones y el cálculo interno.
     */
    public Estudiante registrar(Estudiante estudiante) {
        if (estudiante == null) {
            throw new IllegalArgumentException("El estudiante no puede ser nulo.");
        }
        return registrarNuevo(
                estudiante.getId(),
                estudiante.getApellidos(),
                estudiante.getNombres(),
                estudiante.getEdad(),
                estudiante.getEmail(),
                estudiante.getNotaP1(),
                estudiante.getNotaP2(),
                estudiante.getNotaP3()
        );
    }

    /**
     * Actualiza los datos editables de un estudiante existente y recalcula internamente promedio y resultado.
     */
    public boolean actualizar(Estudiante estudiante) {
        if (estudiante == null || estudiante.getId() == null) {
            throw new IllegalArgumentException("El estudiante y su ID no pueden ser nulos.");
        }
        String idLimpio = normalizarYValidarId(estudiante.getId(), false);
        if (repositorio.buscarPorId(idLimpio) == null) {
            throw new IllegalArgumentException("No existe ningún estudiante registrado con el ID: " + idLimpio);
        }
        validarCamposObligatorios(
                estudiante.getApellidos(),
                estudiante.getNombres(),
                estudiante.getEdad(),
                estudiante.getEmail(),
                estudiante.getNotaP1(),
                estudiante.getNotaP2(),
                estudiante.getNotaP3()
        );

        Estudiante actualizado = new Estudiante(
                idLimpio,
                estudiante.getApellidos().trim(),
                estudiante.getNombres().trim(),
                estudiante.getEdad(),
                estudiante.getEmail().trim(),
                redondear2Decimales(estudiante.getNotaP1()),
                redondear2Decimales(estudiante.getNotaP2()),
                redondear2Decimales(estudiante.getNotaP3())
        );
        aplicarEvaluacionInterna(actualizado);
        boolean ok = repositorio.actualizar(actualizado);
        if (ok) {
            notificar(ObservadorEstudiantes.EVENTO_ACTUALIZADO, actualizado);
        }
        return ok;
    }

    public boolean eliminar(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID a eliminar no puede estar vacío.");
        }
        String idLimpio = id.trim().toUpperCase();
        Estudiante existente = repositorio.buscarPorId(idLimpio);
        if (existente == null) {
            throw new IllegalArgumentException("No existe ningún estudiante registrado con el ID: " + idLimpio);
        }
        boolean ok = repositorio.eliminar(idLimpio);
        if (ok) {
            notificar(ObservadorEstudiantes.EVENTO_ELIMINADO, existente);
        }
        return ok;
    }

    public Estudiante buscarPorId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID a consultar no puede estar vacío.");
        }
        return repositorio.buscarPorId(id.trim().toUpperCase());
    }

    public List<Estudiante> listar() {
        return repositorio.listar();
    }

    // ==========================================
    // REPORTE DE APROBADOS Y NO APROBADOS
    // ==========================================

    public List<Estudiante> listarAprobados() {
        return repositorio.listar().stream()
                .filter(Estudiante::estaAprobado)
                .collect(Collectors.toList());
    }

    public List<Estudiante> listarNoAprobados() {
        return repositorio.listar().stream()
                .filter(e -> !e.estaAprobado())
                .collect(Collectors.toList());
    }

    public double calcularPromedioGeneralCurso() {
        List<Estudiante> todos = repositorio.listar();
        if (todos.isEmpty()) {
            return 0.0;
        }
        double suma = 0.0;
        for (Estudiante e : todos) {
            suma += e.getPromedio();
        }
        return redondear2Decimales(suma / todos.size());
    }

    /**
     * Genera el reporte académico consolidado detallando quiénes aprueban y quiénes no aprueban.
     */
    public String generarReporteAprobacionTexto() {
        List<Estudiante> todos = listar();
        List<Estudiante> aprobados = listarAprobados();
        List<Estudiante> noAprobados = listarNoAprobados();
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        StringBuilder sb = new StringBuilder();
        sb.append("==========================================================================================\n");
        sb.append("                    REPORTE ACADÉMICO DE APROBACIÓN DE ESTUDIANTES                        \n");
        sb.append("==========================================================================================\n");
        sb.append("Fecha de generación : ").append(fecha).append("\n");
        sb.append("Estrategia activa   : ").append(estrategiaEvaluacion.obtenerNombre())
                .append(" [").append(estrategiaEvaluacion.obtenerFormulaDescripcion()).append("]\n");
        sb.append("Total registrados   : ").append(todos.size())
                .append("  |  Aprobados: ").append(aprobados.size())
                .append("  |  No aprobados: ").append(noAprobados.size())
                .append(String.format("  |  Promedio del curso: %.2f%n", calcularPromedioGeneralCurso()));
        sb.append("------------------------------------------------------------------------------------------\n\n");

        sb.append("1. ESTUDIANTES APROBADOS (Promedio >= 14.00) — Total: ").append(aprobados.size()).append("\n");
        sb.append("------------------------------------------------------------------------------------------\n");
        agregarTablaTexto(sb, aprobados);

        sb.append("\n2. ESTUDIANTES NO APROBADOS (Promedio < 14.00) — Total: ").append(noAprobados.size()).append("\n");
        sb.append("------------------------------------------------------------------------------------------\n");
        agregarTablaTexto(sb, noAprobados);

        sb.append("==========================================================================================\n");
        return sb.toString();
    }

    private void agregarTablaTexto(StringBuilder sb, List<Estudiante> lista) {
        if (lista.isEmpty()) {
            sb.append("   (Sin registros en esta categoría)\n");
            return;
        }
        sb.append(String.format("%-11s | %-28s | %-28s | %6s | %6s | %6s | %8s | %-12s%n",
                "ID", "APELLIDOS Y NOMBRES", "EMAIL", "P1", "P2", "P3", "PROMEDIO", "RESULTADO"));
        sb.append("-----------------------------------------------------------------------------------------------------------------------\n");
        for (Estudiante e : lista) {
            String nombreComp = e.getNombreCompleto();
            if (nombreComp.length() > 28) {
                nombreComp = nombreComp.substring(0, 28);
            }
            String mail = e.getEmail();
            if (mail.length() > 28) {
                mail = mail.substring(0, 28);
            }
            sb.append(String.format("%-11s | %-28s | %-28s | %6.2f | %6.2f | %6.2f | %8.2f | %-12s%n",
                    e.getId(), nombreComp, mail, e.getNotaP1(), e.getNotaP2(), e.getNotaP3(), e.getPromedio(), e.getResultado()));
        }
    }

    private static double redondear2Decimales(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
