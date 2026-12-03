package presentacion;

import logica.EstrategiaPromedioPonderado;
import logica.EstrategiaPromedioSimple;
import logica.EstudianteServicio;
import modelo.Estudiante;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Interfaz de Usuario en Modo Consola.
 * Capa: Presentacion.
 */
public class EstudianteUI {

    private final EstudianteServicio servicio;
    private final Scanner scanner;

    public EstudianteUI(EstudianteServicio servicio) {
        this.servicio = servicio;
        this.scanner = new Scanner(System.in);
    }

    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ");
            System.out.println();
            switch (opcion) {
                case 1 -> registrarEstudiante();
                case 2 -> consultarPorId();
                case 3 -> listarTodos();
                case 4 -> actualizarEstudiante();
                case 5 -> eliminarEstudiante();
                case 6 -> System.out.println(servicio.generarReporteAprobacionTexto());
                case 7 -> cambiarEstrategia();
                case 0 -> System.out.println("Saliendo del sistema...");
                default -> System.out.println("Opción no válida.");
            }
            if (opcion != 0) {
                System.out.println("\nPresione ENTER para continuar...");
                scanner.nextLine();
            }
        } while (opcion != 0);
    }

    private void mostrarMenu() {
        System.out.println("============================================================");
        System.out.println("        CRUD NOTAS DE ESTUDIANTES - MODO CONSOLA            ");
        System.out.println("  [Patrones: Strategy + Observer | ID: L00XXXXXX]           ");
        System.out.println("  Estrategia activa: " + servicio.getEstrategiaEvaluacion().obtenerNombre());
        System.out.println("============================================================");
        System.out.println("1. Registrar nuevo estudiante");
        System.out.println("2. Consultar estudiante por ID");
        System.out.println("3. Listar todos los estudiantes");
        System.out.println("4. Actualizar datos y notas de estudiante");
        System.out.println("5. Eliminar estudiante");
        System.out.println("6. Generar reporte de aprobados y no aprobados");
        System.out.println("7. Cambiar estrategia de evaluación (Strategy)");
        System.out.println("0. Salir");
        System.out.println("============================================================");
    }

    private void registrarEstudiante() {
        String proximo = servicio.previsualizarSiguienteId();
        System.out.print("Ingrese ID L00XXXXXX (o ENTER para automático [" + proximo + "]): ");
        String idOpc = scanner.nextLine().trim();
        String apellidos = leerTexto("Apellidos: ");
        String nombres = leerTexto("Nombres: ");
        int edad = leerEntero("Edad (18 a 60): ");
        String email = leerTexto("Email (usuario@dominio): ");
        double p1 = leerDecimal("Nota P1 (0 a 20): ");
        double p2 = leerDecimal("Nota P2 (0 a 20): ");
        double p3 = leerDecimal("Nota P3 (0 a 20): ");

        try {
            Estudiante e = servicio.registrarNuevo(idOpc, apellidos, nombres, edad, email, p1, p2, p3);
            System.out.printf(Locale.US, "Registrado con ID %s | Promedio calculado: %.2f | Resultado: %s%n",
                    e.getId(), e.getPromedio(), e.getResultado());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    private void consultarPorId() {
        String id = leerTexto("ID a buscar (ej: L00000001): ");
        try {
            Estudiante e = servicio.buscarPorId(id);
            if (e != null) {
                System.out.println(e);
            } else {
                System.out.println("No existe estudiante con ID " + id);
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    private void listarTodos() {
        List<Estudiante> lista = servicio.listar();
        if (lista.isEmpty()) {
            System.out.println("No hay registros.");
            return;
        }
        for (Estudiante e : lista) {
            System.out.printf(Locale.US, "%s | %-24s | %2d años | %-26s | P1:%.2f P2:%.2f P3:%.2f | Prom:%.2f | %s%n",
                    e.getId(), e.getNombreCompleto(), e.getEdad(), e.getEmail(),
                    e.getNotaP1(), e.getNotaP2(), e.getNotaP3(), e.getPromedio(), e.getResultado());
        }
    }

    private void actualizarEstudiante() {
        String id = leerTexto("ID del estudiante a actualizar: ");
        Estudiante actual = servicio.buscarPorId(id);
        if (actual == null) {
            System.out.println("No existe ningún estudiante con ID " + id);
            return;
        }
        String apellidos = leerTexto("Nuevos apellidos (" + actual.getApellidos() + "): ");
        String nombres = leerTexto("Nuevos nombres (" + actual.getNombres() + "): ");
        int edad = leerEntero("Nueva edad (18 a 60): ");
        String email = leerTexto("Nuevo email: ");
        double p1 = leerDecimal("Nueva Nota P1 (0 a 20): ");
        double p2 = leerDecimal("Nueva Nota P2 (0 a 20): ");
        double p3 = leerDecimal("Nueva Nota P3 (0 a 20): ");

        try {
            Estudiante mod = new Estudiante(actual.getId(), apellidos, nombres, edad, email, p1, p2, p3);
            servicio.actualizar(mod);
            Estudiante rec = servicio.buscarPorId(actual.getId());
            System.out.printf(Locale.US, "Actualizado -> Promedio: %.2f | Resultado: %s%n",
                    rec.getPromedio(), rec.getResultado());
        } catch (IllegalArgumentException ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    private void eliminarEstudiante() {
        String id = leerTexto("ID a eliminar: ");
        try {
            if (servicio.eliminar(id)) {
                System.out.println("Estudiante eliminado correctamente.");
            }
        } catch (IllegalArgumentException ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    private void cambiarEstrategia() {
        System.out.println("1. Promedio Simple: (notaP1 + notaP2 + notaP3) / 3");
        System.out.println("2. Promedio Ponderado: 30% P1 + 30% P2 + 40% P3");
        int op = leerEntero("Elija estrategia: ");
        if (op == 1) {
            servicio.cambiarEstrategiaEvaluacion(new EstrategiaPromedioSimple());
            System.out.println("Estrategia cambiada a Promedio Simple.");
        } else if (op == 2) {
            servicio.cambiarEstrategiaEvaluacion(new EstrategiaPromedioPonderado());
            System.out.println("Estrategia cambiada a Promedio Ponderado.");
        } else {
            System.out.println("Opción no válida.");
        }
    }

    private String leerTexto(String msg) {
        while (true) {
            System.out.print(msg);
            String s = scanner.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Este campo es obligatorio.");
        }
    }

    private int leerEntero(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }

    private double leerDecimal(String msg) {
        while (true) {
            System.out.print(msg);
            try {
                return Double.parseDouble(scanner.nextLine().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número decimal válido.");
            }
        }
    }
}
