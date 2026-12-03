import datos.EstudianteRepositorio;
import datos.EstudianteRepositorioMemoria;
import logica.EstrategiaEvaluacion;
import logica.EstrategiaPromedioSimple;
import logica.EstudianteServicio;
import logica.ObservadorEstudiantes;
import modelo.Estudiante;
import presentacion.EstudianteUI;
import presentacion.EstudianteVentana;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;

/**
 * Punto de entrada principal de la aplicación CRUD de Notas de Estudiantes.
 * Arquitectura por capas: datos, logica, modelo y presentacion.
 * Patrones GoF aplicados: Strategy (cálculo intercambiable de promedio/aprobación)
 * y Observer (sincronización automática multi-vista y de consola).
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("Iniciando sistema CRUD de Notas de Estudiantes...");

        // 1. Capa de Datos: Repositorio en memoria
        EstudianteRepositorio repositorio = new EstudianteRepositorioMemoria();

        // 2. Capa de Lógica: Estrategia oficial por defecto (Promedio Simple: (P1+P2+P3)/3, aprueba >= 14)
        EstrategiaEvaluacion estrategiaInicial = new EstrategiaPromedioSimple();
        EstudianteServicio servicio = new EstudianteServicio(repositorio, estrategiaInicial);

        // 3. Patrón Observer: Observador concreto de auditoría en consola
        servicio.suscribir(new ObservadorEstudiantes() {
            @Override
            public void alCambiarEstudiantes(String tipoEvento, Estudiante afectado) {
                if (afectado != null) {
                    System.out.printf(
                            Locale.US,
                            "[OBSERVER] Evento %s -> %s (%s) | Promedio: %.2f | Estado: %s%n",
                            tipoEvento,
                            afectado.getId(),
                            afectado.getNombreCompleto(),
                            afectado.getPromedio(),
                            afectado.getResultado()
                    );
                } else {
                    System.out.println("[OBSERVER] Evento " + tipoEvento + " -> Estrategia activa: "
                            + servicio.getEstrategiaEvaluacion().obtenerNombre());
                }
            }
        });

        // 4. Precarga obligatoria: 4 estudiantes (2 aprobados y 2 reprobados / "No aprobado")
        inicializarDatosQuemados(servicio);

        // 5. Capa de Presentación: Modo gráfico o consola
        boolean modoConsola = false;
        for (String arg : args) {
            if ("--console".equalsIgnoreCase(arg) || "-c".equalsIgnoreCase(arg)) {
                modoConsola = true;
                break;
            }
        }

        if (modoConsola || GraphicsEnvironment.isHeadless()) {
            new EstudianteUI(servicio).iniciar();
        } else {
            configurarLookAndFeel();
            SwingUtilities.invokeLater(() -> {
                EstudianteVentana ventana = new EstudianteVentana(servicio);
                ventana.setVisible(true);
            });
        }
    }

    private static void inicializarDatosQuemados(EstudianteServicio servicio) {
        if (servicio.listar().isEmpty()) {
            // 2 Estudiantes Aprobados (Promedio >= 14.00)
            servicio.registrarNuevo(
                    null, "Mendoza Silva", "Carlos Andrés", 21,
                    "carlos.mendoza@universidad.edu.ec", 16.50, 15.00, 17.50
            ); // L00000001 -> Promedio 16.33 -> Aprobado

            servicio.registrarNuevo(
                    null, "Morales Vega", "Lucía Fernanda", 19,
                    "lucia.morales@universidad.edu.ec", 14.00, 14.50, 15.00
            ); // L00000002 -> Promedio 14.50 -> Aprobado

            // 2 Estudiantes Reprobados ("No aprobado", Promedio < 14.00)
            servicio.registrarNuevo(
                    null, "Herrera Castro", "Mateo Sebastián", 22,
                    "mateo.herrera@universidad.edu.ec", 11.00, 12.50, 10.00
            ); // L00000003 -> Promedio 11.17 -> No aprobado

            servicio.registrarNuevo(
                    null, "Ríos Salazar", "Valentina Sofía", 20,
                    "valentina.rios@universidad.edu.ec", 13.50, 12.00, 13.00
            ); // L00000004 -> Promedio 12.83 -> No aprobado
        }
    }

    private static void configurarLookAndFeel() {
        try {
            System.setProperty("awt.useSystemAAFontSettings", "on");
            System.setProperty("swing.aatext", "true");
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}
