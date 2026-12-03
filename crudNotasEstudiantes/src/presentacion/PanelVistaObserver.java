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
import java.io.Serial;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Vista interactiva dedicada al Patrón de Comportamiento Observer.
 * Registra en tiempo real todos los eventos emitidos por EstudianteServicio y permite
 * probar la suscripción y desuscripción dinámica sin afectar a las demás vistas.
 */
public final class PanelVistaObserver extends JPanel implements ObservadorEstudiantes {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final transient EstudianteServicio servicio;
    private boolean suscritoActualmente = true;

    private int totalCreados = 0;
    private int totalActualizados = 0;
    private int totalEliminados = 0;

    private JLabel lblTotalSuscriptores;
    private JLabel lblContadorCreados;
    private JLabel lblContadorActualizados;
    private JLabel lblContadorEliminados;
    private JLabel lblEstadoPanel;
    private JButton btnAlternarSuscripcion;
    private DefaultTableModel modeloEventos;

    public PanelVistaObserver(EstudianteServicio servicio) {
        this.servicio = servicio;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        add(crearSeccionMetricasYControles(), BorderLayout.NORTH);
        add(crearSeccionBitacora(), BorderLayout.CENTER);

        servicio.suscribir(this);
        actualizarIndicadores();
        registrarFilaBitacora("SISTEMA", "—", "PanelVistaObserver",
                "Suscrito a EstudianteServicio (SujetoEstudiantes)");
    }

    @Override
    public void alCambiarEstudiantes(String tipoEvento, Estudiante afectado) {
        SwingUtilities.invokeLater(() -> {
            if (ObservadorEstudiantes.EVENTO_CREADO.equals(tipoEvento)) {
                totalCreados++;
            } else if (ObservadorEstudiantes.EVENTO_ACTUALIZADO.equals(tipoEvento)) {
                totalActualizados++;
            } else if (ObservadorEstudiantes.EVENTO_ELIMINADO.equals(tipoEvento)) {
                totalEliminados++;
            }

            String id = afectado != null ? afectado.getId() : "TODOS";
            String estTexto = afectado != null
                    ? String.format(Locale.US, "%s (Prom: %.2f - %s)", afectado.getNombreCompleto(), afectado.getPromedio(), afectado.getResultado())
                    : servicio.getEstrategiaEvaluacion().obtenerNombre();
            registrarFilaBitacora(tipoEvento, id, estTexto, "Notificado por EstudianteServicio.notificar()");
            actualizarIndicadores();
        });
    }

    private JPanel crearSeccionMetricasYControles() {
        JPanel contenedor = new JPanel(new BorderLayout(0, 12));
        contenedor.setOpaque(false);

        JPanel barraControl = EstudianteVentana.crearTarjetaBlanca();
        barraControl.setLayout(new BorderLayout(16, 8));
        barraControl.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 3));
        textos.setOpaque(false);

        JLabel titulo = new JLabel("PATRÓN OBSERVER — Suscripción Múltiple y Notificación Automática");
        titulo.setFont(EstudianteVentana.FONT_REGULAR_BOLD);
        titulo.setForeground(EstudianteVentana.COLOR_TEXT_PRIMARY);

        JLabel subtitulo = new JLabel("Use 'Desuscribir este Panel' y opere en Gestión CRUD para verificar el desacoplamiento de observadores.");
        subtitulo.setFont(EstudianteVentana.FONT_SUBTITLE);
        subtitulo.setForeground(EstudianteVentana.COLOR_TEXT_SECONDARY);

        textos.add(titulo);
        textos.add(subtitulo);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controles.setOpaque(false);

        lblEstadoPanel = new JLabel("Estado: SUSCRITO");
        lblEstadoPanel.setFont(EstudianteVentana.FONT_BADGE);
        lblEstadoPanel.setForeground(EstudianteVentana.COLOR_SUCCESS_TEXT);

        btnAlternarSuscripcion = EstudianteVentana.crearBotonAccionEstilizado(
                "Desuscribir este Panel",
                EstudianteVentana.COLOR_DANGER_BG,
                new Color(254, 226, 226),
                EstudianteVentana.COLOR_DANGER_TEXT,
                EstudianteVentana.COLOR_DANGER_BORDER,
                e -> alternarSuscripcion()
        );

        JButton btnLimpiar = EstudianteVentana.crearBotonAccionEstilizado(
                "Limpiar Bitácora",
                EstudianteVentana.COLOR_SURFACE,
                EstudianteVentana.COLOR_SECONDARY_HOVER,
                EstudianteVentana.COLOR_TEXT_PRIMARY,
                EstudianteVentana.COLOR_BORDER,
                e -> modeloEventos.setRowCount(0)
        );

        controles.add(lblEstadoPanel);
        controles.add(btnAlternarSuscripcion);
        controles.add(btnLimpiar);

        barraControl.add(textos, BorderLayout.CENTER);
        barraControl.add(controles, BorderLayout.EAST);

        JPanel gridTarjetas = new JPanel(new GridLayout(1, 4, 14, 0));
        gridTarjetas.setOpaque(false);

        lblTotalSuscriptores = new JLabel("0");
        lblContadorCreados = new JLabel("0");
        lblContadorActualizados = new JLabel("0");
        lblContadorEliminados = new JLabel("0");

        gridTarjetas.add(crearMiniTarjeta("OBSERVADORES ACTIVOS", lblTotalSuscriptores, EstudianteVentana.COLOR_ACCENT_TEXT));
        gridTarjetas.add(crearMiniTarjeta("EVENTOS CREADO", lblContadorCreados, EstudianteVentana.COLOR_SUCCESS_TEXT));
        gridTarjetas.add(crearMiniTarjeta("EVENTOS ACTUALIZADO", lblContadorActualizados, EstudianteVentana.COLOR_TEXT_PRIMARY));
        gridTarjetas.add(crearMiniTarjeta("EVENTOS ELIMINADO", lblContadorEliminados, EstudianteVentana.COLOR_DANGER_TEXT));

        contenedor.add(barraControl, BorderLayout.NORTH);
        contenedor.add(gridTarjetas, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearMiniTarjeta(String etiqueta, JLabel lblValor, Color colorValor) {
        JPanel card = EstudianteVentana.crearTarjetaBlanca();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel lblTit = new JLabel(etiqueta);
        lblTit.setFont(EstudianteVentana.FONT_CARD_LABEL);
        lblTit.setForeground(EstudianteVentana.COLOR_TEXT_SECONDARY);

        lblValor.setFont(EstudianteVentana.FONT_CARD_VALUE);
        lblValor.setForeground(colorValor);

        card.add(lblTit);
        card.add(Box.createVerticalStrut(4));
        card.add(lblValor);
        return card;
    }

    private JPanel crearSeccionBitacora() {
        JPanel card = EstudianteVentana.crearTarjetaBlanca();
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 18, 16, 18));

        JLabel lbl = new JLabel("Bitácora en Vivo de Notificaciones Emitidas por EstudianteServicio (alCambiarEstudiantes)");
        lbl.setFont(EstudianteVentana.FONT_REGULAR_BOLD);
        lbl.setForeground(EstudianteVentana.COLOR_TEXT_PRIMARY);
        card.add(lbl, BorderLayout.NORTH);

        String[] cols = {"Hora", "Tipo de Evento", "ID Afectado", "Estudiante / Estrategia", "Detalle"};
        modeloEventos = new DefaultTableModel(cols, 0) {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabla = new JTable(modeloEventos);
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
                if (c == 0 || c == 2) {
                    l.setFont(new Font("Monospaced", Font.BOLD, 12));
                    l.setForeground(EstudianteVentana.COLOR_TEXT_SECONDARY);
                } else if (c == 1) {
                    l.setFont(EstudianteVentana.FONT_BADGE);
                    String ev = String.valueOf(val);
                    if (ObservadorEstudiantes.EVENTO_CREADO.equals(ev)) {
                        l.setForeground(EstudianteVentana.COLOR_SUCCESS_TEXT);
                    } else if (ObservadorEstudiantes.EVENTO_ELIMINADO.equals(ev)) {
                        l.setForeground(EstudianteVentana.COLOR_DANGER_TEXT);
                    } else {
                        l.setForeground(EstudianteVentana.COLOR_ACCENT_TEXT);
                    }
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

    private void alternarSuscripcion() {
        if (suscritoActualmente) {
            servicio.desuscribir(this);
            suscritoActualmente = false;
            lblEstadoPanel.setText("Estado: DESUSCRITO");
            lblEstadoPanel.setForeground(EstudianteVentana.COLOR_DANGER_TEXT);
            btnAlternarSuscripcion.setText("Volver a Suscribir Panel");
            registrarFilaBitacora("CONTROL", "—", "PanelVistaObserver",
                    "Se invocó servicio.desuscribir(this). Este panel queda en pausa.");
        } else {
            servicio.suscribir(this);
            suscritoActualmente = true;
            lblEstadoPanel.setText("Estado: SUSCRITO");
            lblEstadoPanel.setForeground(EstudianteVentana.COLOR_SUCCESS_TEXT);
            btnAlternarSuscripcion.setText("Desuscribir este Panel");
            registrarFilaBitacora("CONTROL", "—", "PanelVistaObserver",
                    "Se invocó servicio.suscribir(this). Recepción reactivada.");
        }
        actualizarIndicadores();
    }

    public void actualizarIndicadores() {
        lblTotalSuscriptores.setText(String.valueOf(servicio.contarObservadores()));
        lblContadorCreados.setText(String.valueOf(totalCreados));
        lblContadorActualizados.setText(String.valueOf(totalActualizados));
        lblContadorEliminados.setText(String.valueOf(totalEliminados));
    }

    private void registrarFilaBitacora(String evento, String id, String estudiante, String detalle) {
        modeloEventos.insertRow(0, new Object[]{
                LocalTime.now().format(FORMATO_HORA),
                evento,
                id,
                estudiante,
                detalle
        });
    }
}
