package presentacion;

import logica.EstudianteServicio;
import logica.ObservadorEstudiantes;
import modelo.Estudiante;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.Serial;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;

/**
 * Vista dedicada al Reporte Académico de Aprobación (Aprobados vs No aprobados).
 * Se actualiza automáticamente como Observador Concreto ante cualquier cambio de notas o estrategia.
 */
public final class PanelReporteAprobacion extends JPanel implements ObservadorEstudiantes {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient EstudianteServicio servicio;
    private DefaultTableModel modeloAprobados;
    private DefaultTableModel modeloNoAprobados;
    private JLabel lblResumenReporte;

    public PanelReporteAprobacion(EstudianteServicio servicio) {
        this.servicio = servicio;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        add(crearCabeceraReporte(), BorderLayout.NORTH);
        add(crearTablasDivididas(), BorderLayout.CENTER);

        refrescarReporte();
        servicio.suscribir(this);
    }

    @Override
    public void alCambiarEstudiantes(String tipoEvento, Estudiante afectado) {
        SwingUtilities.invokeLater(this::refrescarReporte);
    }

    private JPanel crearCabeceraReporte() {
        JPanel card = EstudianteVentana.crearTarjetaBlanca();
        card.setLayout(new BorderLayout(16, 8));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 3));
        textos.setOpaque(false);

        JLabel titulo = new JLabel("REPORTE ACADÉMICO — Nómina Clasificada de Estudiantes Aprobados y No Aprobados");
        titulo.setFont(EstudianteVentana.FONT_REGULAR_BOLD);
        titulo.setForeground(EstudianteVentana.COLOR_TEXT_PRIMARY);

        lblResumenReporte = new JLabel("Resumen de evaluación");
        lblResumenReporte.setFont(EstudianteVentana.FONT_SUBTITLE);
        lblResumenReporte.setForeground(EstudianteVentana.COLOR_TEXT_SECONDARY);

        textos.add(titulo);
        textos.add(lblResumenReporte);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);

        JButton btnVistaTexto = EstudianteVentana.crearBotonAccionEstilizado(
                "Ver Reporte Detallado",
                EstudianteVentana.COLOR_SURFACE,
                EstudianteVentana.COLOR_SECONDARY_HOVER,
                EstudianteVentana.COLOR_TEXT_PRIMARY,
                EstudianteVentana.COLOR_BORDER,
                e -> mostrarDialogoReporteTexto(this, servicio)
        );

        JButton btnExportar = EstudianteVentana.crearBotonAccionEstilizado(
                "Exportar Reporte (.txt)",
                EstudianteVentana.COLOR_PRIMARY_BTN,
                EstudianteVentana.COLOR_PRIMARY_HOVER,
                Color.WHITE,
                null,
                e -> exportarReporteArchivo(this, servicio)
        );

        botones.add(btnVistaTexto);
        botones.add(btnExportar);

        card.add(textos, BorderLayout.CENTER);
        card.add(botones, BorderLayout.EAST);
        return card;
    }

    private JPanel crearTablasDivididas() {
        JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
        grid.setOpaque(false);

        // Panel Aprobados
        JPanel cardAprobados = EstudianteVentana.crearTarjetaBlanca();
        cardAprobados.setLayout(new BorderLayout(0, 10));
        cardAprobados.setBorder(new EmptyBorder(14, 16, 16, 16));

        JLabel lblAp = new JLabel("ESTUDIANTES APROBADOS (Promedio >= 14.00)");
        lblAp.setFont(EstudianteVentana.FONT_REGULAR_BOLD);
        lblAp.setForeground(EstudianteVentana.COLOR_SUCCESS_TEXT);
        cardAprobados.add(lblAp, BorderLayout.NORTH);

        modeloAprobados = crearModeloNoEditable();
        cardAprobados.add(crearTablaEstilizada(modeloAprobados, EstudianteVentana.COLOR_SUCCESS_TEXT), BorderLayout.CENTER);

        // Panel No Aprobados
        JPanel cardReprobados = EstudianteVentana.crearTarjetaBlanca();
        cardReprobados.setLayout(new BorderLayout(0, 10));
        cardReprobados.setBorder(new EmptyBorder(14, 16, 16, 16));

        JLabel lblNoAp = new JLabel("ESTUDIANTES NO APROBADOS (Promedio < 14.00)");
        lblNoAp.setFont(EstudianteVentana.FONT_REGULAR_BOLD);
        lblNoAp.setForeground(EstudianteVentana.COLOR_DANGER_TEXT);
        cardReprobados.add(lblNoAp, BorderLayout.NORTH);

        modeloNoAprobados = crearModeloNoEditable();
        cardReprobados.add(crearTablaEstilizada(modeloNoAprobados, EstudianteVentana.COLOR_DANGER_TEXT), BorderLayout.CENTER);

        grid.add(cardAprobados);
        grid.add(cardReprobados);
        return grid;
    }

    private DefaultTableModel crearModeloNoEditable() {
        return new DefaultTableModel(new String[]{"ID", "Estudiante", "Email", "Promedio", "Resultado"}, 0) {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JScrollPane crearTablaEstilizada(DefaultTableModel modelo, Color colorEstado) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(36);
        tabla.setFont(EstudianteVentana.FONT_REGULAR);
        tabla.setBackground(EstudianteVentana.COLOR_SURFACE);
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(EstudianteVentana.COLOR_BORDER);
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(EstudianteVentana.FONT_CARD_LABEL);
        header.setForeground(EstudianteVentana.COLOR_TEXT_SECONDARY);
        header.setBackground(EstudianteVentana.COLOR_APP_BG);
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                l.setBorder(new EmptyBorder(0, 8, 0, 8));
                if (c == 0) {
                    l.setFont(new Font("Monospaced", Font.BOLD, 12));
                    l.setForeground(EstudianteVentana.COLOR_TEXT_SECONDARY);
                } else if (c == 3 || c == 4) {
                    l.setFont(EstudianteVentana.FONT_BADGE);
                    l.setForeground(colorEstado);
                } else {
                    l.setFont(EstudianteVentana.FONT_REGULAR);
                    l.setForeground(EstudianteVentana.COLOR_TEXT_PRIMARY);
                }
                return l;
            }
        };
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createLineBorder(EstudianteVentana.COLOR_BORDER));
        sp.getViewport().setBackground(EstudianteVentana.COLOR_SURFACE);
        return sp;
    }

    public void refrescarReporte() {
        List<Estudiante> aprobados = servicio.listarAprobados();
        List<Estudiante> noAprobados = servicio.listarNoAprobados();
        int total = aprobados.size() + noAprobados.size();

        modeloAprobados.setRowCount(0);
        for (Estudiante e : aprobados) {
            modeloAprobados.addRow(new Object[]{
                    e.getId(),
                    e.getNombreCompleto(),
                    e.getEmail(),
                    String.format(Locale.US, "%.2f", e.getPromedio()),
                    e.getResultado()
            });
        }

        modeloNoAprobados.setRowCount(0);
        for (Estudiante e : noAprobados) {
            modeloNoAprobados.addRow(new Object[]{
                    e.getId(),
                    e.getNombreCompleto(),
                    e.getEmail(),
                    String.format(Locale.US, "%.2f", e.getPromedio()),
                    e.getResultado()
            });
        }

        double pctAprobacion = total > 0 ? (aprobados.size() * 100.0 / total) : 0.0;
        lblResumenReporte.setText(String.format(
                Locale.US,
                "Total: %d estudiantes  |  Aprobados: %d (%.1f%%)  |  No aprobados: %d  |  Promedio del curso: %.2f  |  Estrategia: %s",
                total, aprobados.size(), pctAprobacion, noAprobados.size(),
                servicio.calcularPromedioGeneralCurso(),
                servicio.getEstrategiaEvaluacion().obtenerNombre()
        ));
    }

    public static void mostrarDialogoReporteTexto(Component padre, EstudianteServicio servicio) {
        Window owner = SwingUtilities.getWindowAncestor(padre);
        JDialog dialog = new JDialog(owner, "Reporte de Aprobados y No Aprobados", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(880, 540);
        dialog.setLocationRelativeTo(padre);
        dialog.getContentPane().setBackground(EstudianteVentana.COLOR_SURFACE);
        dialog.setLayout(new BorderLayout(0, 12));

        JPanel contenedor = new JPanel(new BorderLayout(0, 12));
        contenedor.setOpaque(false);
        contenedor.setBorder(new EmptyBorder(18, 20, 18, 20));

        JTextArea area = new JTextArea(servicio.generarReporteAprobacionTexto());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBackground(EstudianteVentana.COLOR_APP_BG);
        area.setForeground(EstudianteVentana.COLOR_TEXT_PRIMARY);
        area.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane sp = new JScrollPane(area);
        sp.setBorder(BorderFactory.createLineBorder(EstudianteVentana.COLOR_BORDER));
        contenedor.add(sp, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pie.setOpaque(false);

        JButton btnGuardar = EstudianteVentana.crearBotonAccionEstilizado(
                "Guardar como .txt",
                EstudianteVentana.COLOR_PRIMARY_BTN,
                EstudianteVentana.COLOR_PRIMARY_HOVER,
                Color.WHITE,
                null,
                e -> exportarReporteArchivo(dialog, servicio)
        );
        JButton btnCerrar = EstudianteVentana.crearBotonAccionEstilizado(
                "Cerrar",
                EstudianteVentana.COLOR_SURFACE,
                EstudianteVentana.COLOR_SECONDARY_HOVER,
                EstudianteVentana.COLOR_TEXT_PRIMARY,
                EstudianteVentana.COLOR_BORDER,
                e -> dialog.dispose()
        );
        pie.add(btnGuardar);
        pie.add(btnCerrar);
        contenedor.add(pie, BorderLayout.SOUTH);

        dialog.getContentPane().add(contenedor);
        dialog.setVisible(true);
    }

    public static void exportarReporteArchivo(Component padre, EstudianteServicio servicio) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar Reporte de Aprobación");
        chooser.setSelectedFile(new File("reporte_aprobacion_estudiantes.txt"));
        if (chooser.showSaveDialog(padre) == JFileChooser.APPROVE_OPTION) {
            File destino = chooser.getSelectedFile();
            try {
                Files.writeString(destino.toPath(), servicio.generarReporteAprobacionTexto(), StandardCharsets.UTF_8);
                JOptionPane.showMessageDialog(
                        padre,
                        "Reporte exportado correctamente en:\n" + destino.getAbsolutePath(),
                        "Reporte Guardado",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                        padre,
                        "No se pudo guardar el archivo: " + ex.getMessage(),
                        "Error de Escritura",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
