package presentacion;

import datos.EstudianteRepositorio;
import datos.EstudianteRepositorioMemoria;
import logica.EstrategiaPromedioPonderado;
import logica.EstrategiaPromedioSimple;
import logica.EstudianteServicio;
import logica.ObservadorEstudiantes;
import logica.SujetoEstudiantes;
import modelo.Estudiante;
import modelo.GeneradorId;

import java.util.ArrayList;
import java.util.List;

/**
 * Suite de Pruebas Automatizadas sin interacción humana.
 * Verifica todas las reglas de validación (ID L00XXXXXX manual/automático, apellidos, nombres,
 * edad 18-60, email usuario@dominio, notas 0-20), el cálculo interno a 2 decimales,
 * la condición de aprobación (>= 14 Aprobado / No aprobado), el reporte clasificado
 * y los patrones de comportamiento Strategy y Observer.
 */
public class PruebaCrudNotasEstudiantes {

    private static int pruebasTotales = 0;
    private static int pruebasExitosas = 0;

    public static void main(String[] args) {
        System.out.println("======================================================================");
        System.out.println("    SUITE DE PRUEBAS AUTOMATIZADAS - CRUD NOTAS DE ESTUDIANTES        ");
        System.out.println("  [Capas: datos, logica, modelo, presentacion | Strategy + Observer]  ");
        System.out.println("======================================================================");

        GeneradorId.reiniciarParaPruebas();

        EstudianteRepositorio repositorio = new EstudianteRepositorioMemoria();
        EstudianteServicio servicio = new EstudianteServicio(repositorio, new EstrategiaPromedioSimple());

        probarDatosInicialesYCalculoInterno(servicio);
        probarValidacionesCamposYLimites(servicio);
        probarCrudCompleto(servicio);
        probarReporteAprobadosYNoAprobados(servicio);
        probarPatronStrategy(servicio);
        probarPatronObserver(servicio);

        System.out.println("\n======================================================================");
        System.out.printf("RESULTADO FINAL: %d/%d pruebas superadas.%n", pruebasExitosas, pruebasTotales);
        if (pruebasExitosas == pruebasTotales) {
            System.out.println("ESTADO GLOBAL: [TODAS LAS PRUEBAS PASARON EXITOSAMENTE (OK)]");
        } else {
            System.out.println("ESTADO GLOBAL: [HAY PRUEBAS FALLIDAS]");
            System.exit(1);
        }
        System.out.println("======================================================================");
    }

    private static void verificar(String descripcion, boolean condicion) {
        pruebasTotales++;
        if (condicion) {
            pruebasExitosas++;
            System.out.println("  [OK]    " + descripcion);
        } else {
            System.out.println("  [FALLO] " + descripcion);
        }
    }

    private static void probarDatosInicialesYCalculoInterno(EstudianteServicio servicio) {
        System.out.println("\n--- [1] Pruebas de Registro, Promedio a 2 Decimales y Aprobacion (>= 14) ---");

        Estudiante ap1 = servicio.registrarNuevo(
                null, "Mendoza Silva", "Carlos Andres", 21,
                "carlos.mendoza@universidad.edu.ec", 16.50, 15.00, 17.50
        );
        verificar("Generar ID automatico L00000001 y calcular promedio 16.33 -> Aprobado",
                "L00000001".equals(ap1.getId())
                        && Double.compare(ap1.getPromedio(), 16.33) == 0
                        && Estudiante.RESULTADO_APROBADO.equals(ap1.getResultado()));

        Estudiante ap2 = servicio.registrarNuevo(
                null, "Morales Vega", "Lucia Fernanda", 19,
                "lucia.morales@universidad.edu.ec", 14.00, 14.00, 14.00
        );
        verificar("Caso borde exacto 14.00 clasifica como 'Aprobado' (" + ap2.getId() + ")",
                Double.compare(ap2.getPromedio(), 14.00) == 0
                        && Estudiante.RESULTADO_APROBADO.equals(ap2.getResultado()));

        Estudiante rep1 = servicio.registrarNuevo(
                null, "Herrera Castro", "Mateo Sebastian", 22,
                "mateo.herrera@universidad.edu.ec", 11.00, 12.50, 10.00
        );
        verificar("Promedio 11.17 menor a 14 clasifica como 'No aprobado' (" + rep1.getId() + ")",
                Double.compare(rep1.getPromedio(), 11.17) == 0
                        && Estudiante.RESULTADO_NO_APROBADO.equals(rep1.getResultado()));

        Estudiante rep2 = servicio.registrarNuevo(
                null, "Rios Salazar", "Valentina Sofia", 20,
                "valentina.rios@universidad.edu.ec", 13.99, 13.99, 13.99
        );
        verificar("Caso borde 13.99 menor a 14 clasifica como 'No aprobado' (" + rep2.getId() + ")",
                Double.compare(rep2.getPromedio(), 13.99) == 0
                        && Estudiante.RESULTADO_NO_APROBADO.equals(rep2.getResultado()));
    }

    private static void probarValidacionesCamposYLimites(EstudianteServicio servicio) {
        System.out.println("\n--- [2] Pruebas de Validaciones Obligatorias (ID, Nombre, Edad, Email y Notas) ---");

        Estudiante manual = servicio.registrarNuevo(
                "l00000025", "Paredes Luna", "Camila", 24,
                "camila.paredes@dominio.com", 18.0, 17.0, 19.0
        );
        verificar("Permitir ID manual L00XXXXXX normalizado (L00000025)",
                "L00000025".equals(manual.getId()));

        verificar("Rechazar ID duplicado", lanzaExcepcion(() ->
                servicio.registrarNuevo("L00000001", "Duplicado", "Test", 20, "dup@test.com", 15, 15, 15)));

        verificar("Rechazar ID con formato invalido (distinto de L00XXXXXX)", lanzaExcepcion(() ->
                servicio.registrarNuevo("L00123", "Formato", "Malo", 20, "fmt@test.com", 15, 15, 15)));

        verificar("Rechazar apellidos o nombres vacios",
                lanzaExcepcion(() -> servicio.registrarNuevo(null, "  ", "Juan", 20, "j@test.com", 15, 15, 15))
                        && lanzaExcepcion(() -> servicio.registrarNuevo(null, "Perez", "", 20, "j@test.com", 15, 15, 15)));

        verificar("Rechazar edad fuera de 18 a 60 anios (17 y 61)",
                lanzaExcepcion(() -> servicio.registrarNuevo(null, "Menor", "Edad", 17, "m@test.com", 15, 15, 15))
                        && lanzaExcepcion(() -> servicio.registrarNuevo(null, "Mayor", "Edad", 61, "m@test.com", 15, 15, 15)));

        verificar("Rechazar email sin formato usuario@dominio",
                lanzaExcepcion(() -> servicio.registrarNuevo(null, "Correo", "Invalido", 22, "correo_sin_arroba.com", 15, 15, 15))
                        && lanzaExcepcion(() -> servicio.registrarNuevo(null, "Correo", "Invalido", 22, "usuario@dominio", 15, 15, 15)));

        verificar("Rechazar notas fuera del rango 0 a 20 (-1 y 20.5)",
                lanzaExcepcion(() -> servicio.registrarNuevo(null, "Nota", "Negativa", 22, "n@test.com", -1.0, 15, 15))
                        && lanzaExcepcion(() -> servicio.registrarNuevo(null, "Nota", "Excedida", 22, "n@test.com", 15, 20.5, 15)));
    }

    private static void probarCrudCompleto(EstudianteServicio servicio) {
        System.out.println("\n--- [3] Pruebas de Consulta, Actualizacion con Recalculo y Eliminacion ---");

        Estudiante consultado = servicio.buscarPorId("L00000003");
        verificar("Consultar estudiante existente por ID (L00000003)", consultado != null);

        // Actualizar sus notas para que pase de No aprobado a Aprobado
        Estudiante editado = new Estudiante(
                "L00000003", consultado.getApellidos(), consultado.getNombres(),
                consultado.getEdad(), consultado.getEmail(), 15.0, 16.0, 17.0
        );
        servicio.actualizar(editado);
        Estudiante trasEdicion = servicio.buscarPorId("L00000003");
        verificar("Actualizar notas recalcula internamente promedio (16.00) y cambia a 'Aprobado'",
                Double.compare(trasEdicion.getPromedio(), 16.00) == 0
                        && Estudiante.RESULTADO_APROBADO.equals(trasEdicion.getResultado()));

        // Revertir L00000003 a reprobado y eliminar el registro manual L00000025 para dejar los 4 iniciales
        servicio.actualizar(new Estudiante(
                "L00000003", consultado.getApellidos(), consultado.getNombres(),
                consultado.getEdad(), consultado.getEmail(), 11.0, 12.5, 10.0
        ));
        boolean eliminado = servicio.eliminar("L00000025");
        verificar("Eliminar estudiante existente (L00000025) y confirmar ausencia",
                eliminado && servicio.buscarPorId("L00000025") == null);
    }

    private static void probarReporteAprobadosYNoAprobados(EstudianteServicio servicio) {
        System.out.println("\n--- [4] Pruebas de Reporte de Aprobados y No Aprobados ---");

        verificar("Nomina contiene 2 estudiantes aprobados y 2 no aprobados",
                servicio.listarAprobados().size() == 2 && servicio.listarNoAprobados().size() == 2);

        String reporte = servicio.generarReporteAprobacionTexto();
        verificar("Texto del reporte incluye secciones de APROBADOS y NO APROBADOS con sus integrantes",
                reporte.contains("ESTUDIANTES APROBADOS")
                        && reporte.contains("ESTUDIANTES NO APROBADOS")
                        && reporte.contains("Mendoza Silva")
                        && reporte.contains("Herrera Castro"));
    }

    private static void probarPatronStrategy(EstudianteServicio servicio) {
        System.out.println("\n--- [5] Pruebas del Patron Strategy (Intercambio de Evaluacion en Caliente) ---");

        // Estudiante con P1=10, P2=10, P3=20:
        // En Promedio Simple: (10+10+20)/3 = 13.33 -> No aprobado
        // En Promedio Ponderado (30-30-40): 3 + 3 + 8 = 14.00 -> Aprobado
        Estudiante casoStrategy = servicio.registrarNuevo(
                null, "Vargas Soto", "Daniel", 23, "daniel.vargas@universidad.edu.ec", 10.0, 10.0, 20.0
        );
        verificar("Strategy Simple: (10 + 10 + 20)/3 = 13.33 -> 'No aprobado'",
                Double.compare(casoStrategy.getPromedio(), 13.33) == 0
                        && Estudiante.RESULTADO_NO_APROBADO.equals(casoStrategy.getResultado()));

        servicio.cambiarEstrategiaEvaluacion(new EstrategiaPromedioPonderado());
        Estudiante recalculado = servicio.buscarPorId(casoStrategy.getId());
        verificar("Strategy Ponderado (30-30-40): recalcula a 14.00 -> cambia a 'Aprobado'",
                Double.compare(recalculado.getPromedio(), 14.00) == 0
                        && Estudiante.RESULTADO_APROBADO.equals(recalculado.getResultado()));

        // Restaurar estrategia simple
        servicio.cambiarEstrategiaEvaluacion(new EstrategiaPromedioSimple());
        servicio.eliminar(casoStrategy.getId());
    }

    private static void probarPatronObserver(EstudianteServicio servicio) {
        System.out.println("\n--- [6] Pruebas del Patron Observer (Suscripcion Multiple y Desuscripcion) ---");

        SujetoEstudiantes sujeto = servicio;
        List<String> eventosObs1 = new ArrayList<>();
        List<String> eventosObs2 = new ArrayList<>();
        ObservadorEstudiantes obs1 = (tipo, af) -> eventosObs1.add(tipo);
        ObservadorEstudiantes obs2 = (tipo, af) -> eventosObs2.add(tipo);

        sujeto.suscribir(obs1);
        sujeto.suscribir(obs2);
        verificar("Observer: registrar 2 observadores simultaneos en SujetoEstudiantes",
                sujeto.contarObservadores() == 2);

        Estudiante temp = servicio.registrarNuevo(
                null, "Prueba", "Observer", 25, "obs@universidad.edu.ec", 15, 15, 15
        );
        servicio.actualizar(new Estudiante(
                temp.getId(), "Prueba", "Observer Editado", 25, "obs@universidad.edu.ec", 16, 16, 16
        ));
        servicio.cambiarEstrategiaEvaluacion(new EstrategiaPromedioPonderado());
        servicio.cambiarEstrategiaEvaluacion(new EstrategiaPromedioSimple());

        sujeto.desuscribir(obs1);
        eventosObs1.clear();
        eventosObs2.clear();
        servicio.eliminar(temp.getId());

        verificar("Observer: tras desuscribir obs1, solo obs2 recibe EVENTO_ELIMINADO",
                eventosObs1.isEmpty() && eventosObs2.contains(ObservadorEstudiantes.EVENTO_ELIMINADO));

        sujeto.desuscribir(obs2);
    }

    private static boolean lanzaExcepcion(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return true;
        }
    }
}
