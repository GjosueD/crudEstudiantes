package presentacion;

import logica.EstrategiaEvaluacion;
import logica.EstrategiaPromedioPonderado;
import logica.EstrategiaPromedioSimple;
import logica.EstudianteServicio;
import logica.ObservadorEstudiantes;
import modelo.Estudiante;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.Serial;
import java.util.List;
import java.util.Locale;

/**
 * Vista interactiva dedicada al Patrón de Comportamiento Strategy.
 * Permite alternar en tiempo de ejecución la EstrategiaEvaluacion inyectada en el Contexto
 * (EstudianteServicio) y observar cómo se recalculan automáticamente los promedios y resultados.
 */
public final class PanelVistaStrategy extends JPanel implements ObservadorEstudiantes {

    @Serial
    private static final long serialVersionUID = 1L;

    private final transient EstudianteServicio servicio;
    private final transient List<EstrategiaEvaluacion> estrategiasDisponibles = List.of(
            new EstrategiaPromedioSimple(),
            new EstrategiaPromedioPonderado()
    );

    private JPanel contenedorTarjetasEstrategia;
    private JLabel lblFormulaActiva;
    private DefaultTableModel modeloComparativo;

    public PanelVistaStrategy(EstudianteServicio servicio) {
        this.servicio = servicio;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        add(crearSelectorEstrategias(), BorderLayout.NORTH);
        add(crearTablaComparativa(), BorderLayout.CENTER);

        refrescarVista();
        servicio.suscribir(this);
    }

    @Override
    public void alCambiarEstudiantes(String tipoEvento, Estudiante afectado) {
        SwingUtilities.invokeLater(this::refrescarVista);
    }

    private JPanel crearSelectorEstrategias() {
        JPanel card = EstudianteVentana.crearTarjetaBlanca();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 3));
        textos.setOpaque(false);

        JLabel titulo = new JLabel("PATRÓN STRATEGY — Intercambio Dinámico del Algoritmo de Cálculo de Promedio");
        titulo.setFont(EstudianteVentana.FONT_REGULAR_BOLD);
        titulo.setForeground(EstudianteVentana.COLOR_TEXT_PRIMARY);

        lblFormulaActiva = new JLabel("Estrategia actual: " + servicio.getEstrategiaEvaluacion().obtenerNombre());
        lblFormulaActiva.setFont(EstudianteVentana.FONT_SUBTITLE);
        lblFormulaActiva.setForeground(EstudianteVentana.COLOR_ACCENT_TEXT);

        textos.add(titulo);
        textos.add(lblFormulaActiva);
        card.add(textos, BorderLayout.NORTH);

        contenedorTarjetasEstrategia = new JPanel(new GridLayout(1, estrategiasDisponibles.size(), 14, 0));
        contenedorTarjetasEstrategia.setOpaque(false);
        card.add(contenedorTarjetasEstrategia, BorderLayout.CENTER);

        return card;
    }

    private JPanel crearTablaComparativa() {
        JPanel card = EstudianteVentana.crearTarjetaBlanca();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 18, 16, 18));

        JLabel lbl = new JLabel("Evaluación Recalculada por el Contexto (EstudianteServicio) con la Estrategia Activa");
        lbl.setFont(EstudianteVentana.FONT_REGULAR_BOLD);
        lbl.setForeground(EstudianteVentana.COLOR_TEXT_PRIMARY);
        card.add(lbl, BorderLayout.NORTH);

        String[] cols = {"ID", "Estudiante", "Nota P1", "Nota P2", "Nota P3", "Promedio Activo", "Resultado Activo"};
        modeloComparativo = new DefaultTableModel(cols, 0) {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabla = new JTable(modeloComparativo);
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
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (c == 0) {
                    l.setFont(new Font("Monospaced", Font.BOLD, 12));
                    l.setForeground(EstudianteVentana.COLOR_TEXT_SECONDARY);
                } else if (c == 5) {
                    l.setFont(EstudianteVentana.FONT_REGULAR_BOLD);
                    l.setForeground(EstudianteVentana.COLOR_TEXT_PRIMARY);
                } else if (c == 6) {
                    l.setFont(EstudianteVentana.FONT_BADGE);
                    boolean ap = Estudiante.RESULTADO_APROBADO.equalsIgnoreCase(String.valueOf(val));
                    l.setForeground(ap ? EstudianteVentana.COLOR_SUCCESS_TEXT : EstudianteVentana.COLOR_DANGER_TEXT);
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
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private void reconstruirTarjetas() {
        contenedorTarjetasEstrategia.removeAll();
        String nombreActual = servicio.getEstrategiaEvaluacion().obtenerNombre();

        for (EstrategiaEvaluacion est : estrategiasDisponibles) {
            boolean activa = est.obtenerNombre().equals(nombreActual);
            JPanel pill = new JPanel(new GridLayout(2, 1, 0, 4)) {
                @Serial
                private static final long serialVersionUID = 1L;
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(activa ? EstudianteVentana.COLOR_ACCENT_BTN : EstudianteVentana.COLOR_APP_BG);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(activa ? EstudianteVentana.COLOR_BORDER_FOCUS : EstudianteVentana.COLOR_BORDER);
                    g2.setStroke(new BasicStroke(activa ? 2f : 1f));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setOpaque(false);
            pill.setBorder(new EmptyBorder(12, 16, 12, 16));
            pill.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel lNom = new JLabel((activa ? "[ACTIVA] " : "Seleccionar: ") + est.obtenerNombre());
            lNom.setFont(EstudianteVentana.FONT_REGULAR_BOLD);
            lNom.setForeground(activa ? EstudianteVentana.COLOR_ACCENT_TEXT : EstudianteVentana.COLOR_TEXT_PRIMARY);

            JLabel lDesc = new JLabel("Fórmula: " + est.obtenerFormulaDescripcion());
            lDesc.setFont(EstudianteVentana.FONT_SUBTITLE);
            lDesc.setForeground(EstudianteVentana.COLOR_TEXT_SECONDARY);

            pill.add(lNom);
            pill.add(lDesc);

            pill.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (!est.obtenerNombre().equals(servicio.getEstrategiaEvaluacion().obtenerNombre())) {
                        servicio.cambiarEstrategiaEvaluacion(est);
                    }
                }
            });

            contenedorTarjetasEstrategia.add(pill);
        }
        contenedorTarjetasEstrategia.revalidate();
        contenedorTarjetasEstrategia.repaint();
    }

    public void refrescarVista() {
        lblFormulaActiva.setText("Estrategia activa en EstudianteServicio: "
                + servicio.getEstrategiaEvaluacion().obtenerNombre()
                + "  —  " + servicio.getEstrategiaEvaluacion().obtenerFormulaDescripcion());
        reconstruirTarjetas();

        modeloComparativo.setRowCount(0);
        for (Estudiante e : servicio.listar()) {
            modeloComparativo.addRow(new Object[]{
                    e.getId(),
                    e.getNombreCompleto(),
                    String.format(Locale.US, "%.2f", e.getNotaP1()),
                    String.format(Locale.US, "%.2f", e.getNotaP2()),
                    String.format(Locale.US, "%.2f", e.getNotaP3()),
                    String.format(Locale.US, "%.2f", e.getPromedio()),
                    e.getResultado()
            });
        }
    }
}
