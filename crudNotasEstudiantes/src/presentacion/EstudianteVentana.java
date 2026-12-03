package presentacion;

import logica.EstudianteServicio;
import logica.ObservadorEstudiantes;
import modelo.Estudiante;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.Serial;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Interfaz Gráfica Principal del Sistema CRUD de Notas de Estudiantes.
 * Capa: Presentacion.
 * Implementa ObservadorEstudiantes para sincronizarse automáticamente ante cambios
 * de registros o de estrategia de evaluación (Strategy + Observer).
 */
public final class EstudianteVentana extends JFrame implements ObservadorEstudiantes {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final String VISTA_CRUD = "CRUD";
    public static final String VISTA_REPORTE = "REPORTE";
    public static final String VISTA_STRATEGY = "STRATEGY";
    public static final String VISTA_OBSERVER = "OBSERVER";

    // Paleta de colores sobria
    public static final Color COLOR_APP_BG = new Color(248, 250, 252);
    public static final Color COLOR_SURFACE = Color.WHITE;
    public static final Color COLOR_BORDER = new Color(226, 232, 240);
    public static final Color COLOR_BORDER_FOCUS = new Color(37, 99, 235);
    public static final Color COLOR_TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color COLOR_TEXT_SECONDARY = new Color(100, 116, 139);

    public static final Color COLOR_PRIMARY_BTN = new Color(15, 23, 42);
    public static final Color COLOR_PRIMARY_HOVER = new Color(30, 41, 59);
    public static final Color COLOR_SECONDARY_BTN = new Color(241, 245, 249);
    public static final Color COLOR_SECONDARY_HOVER = new Color(226, 232, 240);

    public static final Color COLOR_ACCENT_BTN = new Color(238, 242, 255);
    public static final Color COLOR_ACCENT_TEXT = new Color(67, 56, 202);

    public static final Color COLOR_DANGER_BG = new Color(254, 242, 242);
    public static final Color COLOR_DANGER_BORDER = new Color(254, 202, 202);
    public static final Color COLOR_DANGER_TEXT = new Color(220, 38, 38);

    public static final Color COLOR_SUCCESS_BG = new Color(236, 253, 245);
    public static final Color COLOR_SUCCESS_TEXT = new Color(4, 120, 87);
    public static final Color COLOR_SUCCESS_DOT = new Color(16, 185, 129);

    public static final Color COLOR_ROW_ALT = new Color(253, 254, 255);

    public static final Font FONT_HEADER_TITLE = new Font("SansSerif", Font.BOLD, 19);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_CARD_VALUE = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_CARD_LABEL = new Font("SansSerif", Font.BOLD, 11);
    public static final Font FONT_REGULAR = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_REGULAR_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BADGE = new Font("SansSerif", Font.BOLD, 11);

    private final transient EstudianteServicio servicio;

    private CardLayout layoutVistas;
    private JPanel contenedorVistas;
    private String vistaActiva = VISTA_CRUD;
    private final transient List<JButton> botonesNavegacion = new ArrayList<>();

    private PanelReporteAprobacion panelReporte;
    private PanelVistaStrategy panelStrategy;
    private PanelVistaObserver panelObserver;

    private JLabel lblEstrategiaCabecera;
    private JLabel lblTotalEstudiantes;
    private JLabel lblTotalAprobados;
    private JLabel lblTotalNoAprobados;
    private JLabel lblPromedioCurso;

    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTabla;
    private JTextField campoBusqueda;
    private String filtroActual = "TODOS";
    private int filaResaltadaHover = -1;

    public EstudianteVentana(EstudianteServicio servicio) {
        this.servicio = servicio;

        configurarVentana();
        inicializarComponentes();
        cargarDatos();
        servicio.suscribir(this);
        panelObserver.actualizarIndicadores();
    }

    @Override
    public void alCambiarEstudiantes(String tipoEvento, Estudiante afectado) {
        SwingUtilities.invokeLater(this::cargarDatos);
    }

    private void configurarVentana() {
        setTitle("CRUD NOTAS DE ESTUDIANTES");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        int anchoDeseado = Math.min(1220, (int) (pantalla.width * 0.90));
        int altoDeseado = Math.min(750, (int) (pantalla.height * 0.86));

        setMinimumSize(new Dimension(1020, 640));
        setSize(Math.max(1020, anchoDeseado), Math.max(640, altoDeseado));
        setLocationRelativeTo(null);

        getContentPane().setBackground(COLOR_APP_BG);
        setLayout(new BorderLayout(0, 0));
    }

    private void inicializarComponentes() {
        JPanel bloqueSuperior = new JPanel(new BorderLayout(0, 0));
        bloqueSuperior.setBackground(COLOR_SURFACE);
        bloqueSuperior.add(crearCabeceraSuperior(), BorderLayout.NORTH);
        bloqueSuperior.add(crearBarraNavegacionVistas(), BorderLayout.SOUTH);
        add(bloqueSuperior, BorderLayout.NORTH);

        layoutVistas = new CardLayout();
        contenedorVistas = new JPanel(layoutVistas);
        contenedorVistas.setBackground(COLOR_APP_BG);
        contenedorVistas.setBorder(new EmptyBorder(16, 24, 20, 24));

        contenedorVistas.add(crearVistaCrudPrincipal(), VISTA_CRUD);

        panelReporte = new PanelReporteAprobacion(servicio);
        contenedorVistas.add(panelReporte, VISTA_REPORTE);

        panelStrategy = new PanelVistaStrategy(servicio);
        contenedorVistas.add(panelStrategy, VISTA_STRATEGY);

        panelObserver = new PanelVistaObserver(servicio);
        contenedorVistas.add(panelObserver, VISTA_OBSERVER);

        add(contenedorVistas, BorderLayout.CENTER);
    }

    public void mostrarVista(String claveVista) {
        vistaActiva = claveVista;
        layoutVistas.show(contenedorVistas, claveVista);
        if (VISTA_OBSERVER.equals(claveVista) && panelObserver != null) {
            panelObserver.actualizarIndicadores();
        }
        for (JButton b : botonesNavegacion) {
            boolean activo = claveVista.equals(b.getActionCommand());
            b.setForeground(activo ? Color.WHITE : COLOR_TEXT_SECONDARY);
            b.repaint();
        }
    }

    private JPanel crearVistaCrudPrincipal() {
        JPanel panelCrud = new JPanel(new BorderLayout(0, 16));
        panelCrud.setOpaque(false);
        panelCrud.add(crearPanelTarjetasResumen(), BorderLayout.NORTH);
        panelCrud.add(crearPanelCuerpoTabla(), BorderLayout.CENTER);
        return panelCrud;
    }

    // ==========================================
    // 1. CABECERA Y NAVEGACIÓN
    // ==========================================
    private JPanel crearCabeceraSuperior() {
        JPanel cabecera = new JPanel(new BorderLayout(16, 0));
        cabecera.setBackground(COLOR_SURFACE);
        cabecera.setBorder(new EmptyBorder(16, 24, 12, 24));

        JPanel panelTitulos = new JPanel(new GridLayout(2, 1, 0, 2));
        panelTitulos.setOpaque(false);

        JLabel lblTitulo = new JLabel("CRUD NOTAS DE ESTUDIANTES");
        lblTitulo.setFont(FONT_HEADER_TITLE);
        lblTitulo.setForeground(COLOR_TEXT_PRIMARY);

        JLabel lblSubtitulo = new JLabel("Registro de calificaciones, cálculo interno de promedio y estado de aprobación");
        lblSubtitulo.setFont(FONT_SUBTITLE);
        lblSubtitulo.setForeground(COLOR_TEXT_SECONDARY);

        panelTitulos.add(lblTitulo);
        panelTitulos.add(lblSubtitulo);
        cabecera.add(panelTitulos, BorderLayout.WEST);

        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panelEstado.setOpaque(false);

        JPanel pillEstado = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6)) {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_SUCCESS_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(new Color(167, 243, 208));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pillEstado.setOpaque(false);

        JPanel puntoVerde = new JPanel() {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_SUCCESS_DOT);
                g2.fillOval(2, 2, 8, 8);
                g2.dispose();
            }
        };
        puntoVerde.setPreferredSize(new Dimension(12, 12));
        puntoVerde.setOpaque(false);

        lblEstrategiaCabecera = new JLabel("Estrategia: " + servicio.getEstrategiaEvaluacion().obtenerNombre());
        lblEstrategiaCabecera.setFont(FONT_BADGE);
        lblEstrategiaCabecera.setForeground(COLOR_SUCCESS_TEXT);

        pillEstado.add(puntoVerde);
        pillEstado.add(lblEstrategiaCabecera);
        panelEstado.add(pillEstado);

        cabecera.add(panelEstado, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearBarraNavegacionVistas() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        barra.setBackground(COLOR_SURFACE);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER),
                new EmptyBorder(0, 24, 12, 24)
        ));

        barra.add(crearBotonPestana("Gestión de Notas (CRUD)", VISTA_CRUD));
        barra.add(crearBotonPestana("Reporte de Aprobados / No Aprobados", VISTA_REPORTE));
        barra.add(crearBotonPestana("Vista Strategy (Evaluación)", VISTA_STRATEGY));
        barra.add(crearBotonPestana("Vista Observer (Eventos en Vivo)", VISTA_OBSERVER));

        return barra;
    }

    private JButton crearBotonPestana(String texto, String claveVista) {
        JButton btn = new JButton(texto) {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean activa = claveVista.equals(vistaActiva);
                g2.setColor(activa ? COLOR_PRIMARY_BTN : (getModel().isRollover() ? COLOR_SECONDARY_HOVER : COLOR_SECONDARY_BTN));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (!activa) {
                    g2.setColor(COLOR_BORDER);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setActionCommand(claveVista);
        btn.setFont(FONT_BADGE);
        btn.setForeground(claveVista.equals(vistaActiva) ? Color.WHITE : COLOR_TEXT_SECONDARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> mostrarVista(claveVista));
        botonesNavegacion.add(btn);
        return btn;
    }

    // ==========================================
    // 2. TARJETAS DE RESUMEN ACADÉMICO
    // ==========================================
    private JPanel crearPanelTarjetasResumen() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 0));
        grid.setOpaque(false);

        lblTotalEstudiantes = new JLabel("0");
        lblTotalAprobados = new JLabel("0");
        lblTotalNoAprobados = new JLabel("0");
        lblPromedioCurso = new JLabel("0.00");

        grid.add(crearTarjetaMetrica("TOTAL ESTUDIANTES", lblTotalEstudiantes, COLOR_TEXT_PRIMARY));
        grid.add(crearTarjetaMetrica("APROBADOS (>= 14.00)", lblTotalAprobados, COLOR_SUCCESS_TEXT));
        grid.add(crearTarjetaMetrica("NO APROBADOS (< 14.00)", lblTotalNoAprobados, COLOR_DANGER_TEXT));
        grid.add(crearTarjetaMetrica("PROMEDIO DEL CURSO", lblPromedioCurso, COLOR_ACCENT_TEXT));

        return grid;
    }

    private JPanel crearTarjetaMetrica(String titulo, JLabel lblValor, Color colorTexto) {
        JPanel card = crearTarjetaBlanca();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel lblEtiqueta = new JLabel(titulo);
        lblEtiqueta.setFont(FONT_CARD_LABEL);
        lblEtiqueta.setForeground(COLOR_TEXT_SECONDARY);

        lblValor.setFont(FONT_CARD_VALUE);
        lblValor.setForeground(colorTexto);

        card.add(lblEtiqueta);
        card.add(Box.createVerticalStrut(4));
        card.add(lblValor);
        return card;
    }

    // ==========================================
    // 3. TABLA PRINCIPAL Y BARRA DE HERRAMIENTAS
    // ==========================================
    private JPanel crearPanelCuerpoTabla() {
        JPanel cuerpo = crearTarjetaBlanca();
        cuerpo.setLayout(new BorderLayout(0, 0));
        cuerpo.setBorder(new EmptyBorder(16, 18, 18, 18));

        cuerpo.add(crearBarraHerramientas(), BorderLayout.NORTH);
        cuerpo.add(crearTablaAdaptable(), BorderLayout.CENTER);
        return cuerpo;
    }

    private JPanel crearBarraHerramientas() {
        JPanel toolbar = new JPanel(new GridBagLayout());
        toolbar.setOpaque(false);
        toolbar.setBorder(new EmptyBorder(0, 0, 14, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 10);
        gbc.weighty = 1.0;

        campoBusqueda = new JTextField();
        campoBusqueda.setFont(FONT_REGULAR);
        campoBusqueda.setPreferredSize(new Dimension(240, 36));
        campoBusqueda.setMinimumSize(new Dimension(170, 36));
        campoBusqueda.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(COLOR_BORDER, 8),
                new EmptyBorder(4, 10, 4, 10)
        ));
        campoBusqueda.putClientProperty("JTextField.placeholderText", "Buscar por ID, apellidos, nombres o email");

        campoBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrarTabla(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrarTabla(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrarTabla(); }
        });

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.36;
        toolbar.add(campoBusqueda, gbc);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelFiltros.setOpaque(false);
        panelFiltros.add(crearBotonFiltro("Todos", "TODOS"));
        panelFiltros.add(crearBotonFiltro("Aprobados", Estudiante.RESULTADO_APROBADO));
        panelFiltros.add(crearBotonFiltro("No aprobados", Estudiante.RESULTADO_NO_APROBADO));

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        toolbar.add(panelFiltros, gbc);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelAcciones.setOpaque(false);

        JButton btnReporte = crearBotonAcento("Generar Reporte", e -> PanelReporteAprobacion.mostrarDialogoReporteTexto(this, servicio));
        JButton btnNuevo = crearBotonPrimario("Nuevo Estudiante", e -> abrirModalFormularioEstudiante(null));

        panelAcciones.add(btnReporte);
        panelAcciones.add(btnNuevo);

        gbc.gridx = 2;
        gbc.weightx = 0.64;
        gbc.insets = new Insets(0, 0, 0, 0);
        toolbar.add(panelAcciones, gbc);

        return toolbar;
    }

    private JButton crearBotonFiltro(String texto, String claveFiltro) {
        JButton btn = new JButton(texto) {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean seleccionado = filtroActual.equals(claveFiltro);
                g2.setColor(seleccionado ? COLOR_PRIMARY_BTN : COLOR_SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(seleccionado ? COLOR_PRIMARY_BTN : COLOR_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BADGE);
        btn.setForeground(filtroActual.equals(claveFiltro) ? Color.WHITE : COLOR_TEXT_SECONDARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> {
            filtroActual = claveFiltro;
            Container parent = btn.getParent();
            if (parent != null) {
                for (Component c : parent.getComponents()) {
                    if (c instanceof JButton b) {
                        b.setForeground(COLOR_TEXT_SECONDARY);
                        b.repaint();
                    }
                }
            }
            btn.setForeground(Color.WHITE);
            btn.repaint();
            filtrarTabla();
        });
        return btn;
    }

    private JScrollPane crearTablaAdaptable() {
        String[] columnas = {"ID", "APELLIDOS", "NOMBRES", "EDAD", "EMAIL", "P1", "P2", "P3", "PROMEDIO", "RESULTADO", "ACCIONES"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaEstudiantes = new JTable(modeloTabla);
        tablaEstudiantes.setRowHeight(44);
        tablaEstudiantes.setFont(FONT_REGULAR);
        tablaEstudiantes.setSelectionBackground(new Color(241, 245, 249));
        tablaEstudiantes.setSelectionForeground(COLOR_TEXT_PRIMARY);
        tablaEstudiantes.setShowGrid(false);
        tablaEstudiantes.setIntercellSpacing(new Dimension(0, 0));
        tablaEstudiantes.setFillsViewportHeight(true);
        tablaEstudiantes.setBackground(COLOR_SURFACE);
        tablaEstudiantes.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = tablaEstudiantes.getTableHeader();
        header.setFont(FONT_CARD_LABEL);
        header.setForeground(COLOR_TEXT_SECONDARY);
        header.setBackground(COLOR_APP_BG);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDER));
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

        int[] anchos = {95, 130, 130, 55, 195, 52, 52, 52, 78, 110, 145};
        for (int i = 0; i < anchos.length; i++) {
            tablaEstudiantes.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
            if (i == 9) {
                tablaEstudiantes.getColumnModel().getColumn(i).setCellRenderer(new ResultadoBadgeRenderer());
            } else if (i == 10) {
                tablaEstudiantes.getColumnModel().getColumn(i).setCellRenderer(new AccionesCellRenderer());
            } else {
                tablaEstudiantes.getColumnModel().getColumn(i).setCellRenderer(new CeldaTextoRenderer(i));
            }
        }

        tablaEstudiantes.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int row = tablaEstudiantes.rowAtPoint(e.getPoint());
                if (row != filaResaltadaHover) {
                    filaResaltadaHover = row;
                    tablaEstudiantes.repaint();
                }
            }
        });

        tablaEstudiantes.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                filaResaltadaHover = -1;
                tablaEstudiantes.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tablaEstudiantes.rowAtPoint(e.getPoint());
                int col = tablaEstudiantes.columnAtPoint(e.getPoint());
                if (row >= 0 && row < tablaEstudiantes.getRowCount()) {
                    String id = String.valueOf(tablaEstudiantes.getValueAt(row, 0));
                    if (col == 10) {
                        int relX = e.getX() - tablaEstudiantes.getCellRect(row, col, false).x;
                        if (relX < 66) {
                            abrirModalFormularioEstudiante(id);
                        } else {
                            confirmarYEliminar(id);
                        }
                    } else if (e.getClickCount() == 2) {
                        abrirModalFormularioEstudiante(id);
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaEstudiantes);
        scrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER));
        scrollPane.getViewport().setBackground(COLOR_SURFACE);
        return scrollPane;
    }

    // ==========================================
    // 4. CARGA Y FILTRADO AUTOMÁTICO
    // ==========================================
    public void cargarDatos() {
        List<Estudiante> todos = servicio.listar();
        long aprobados = todos.stream().filter(Estudiante::estaAprobado).count();
        long noAprobados = todos.size() - aprobados;

        lblTotalEstudiantes.setText(String.valueOf(todos.size()));
        lblTotalAprobados.setText(String.valueOf(aprobados));
        lblTotalNoAprobados.setText(String.valueOf(noAprobados));
        lblPromedioCurso.setText(String.format(Locale.US, "%.2f", servicio.calcularPromedioGeneralCurso()));
        lblEstrategiaCabecera.setText("Estrategia: " + servicio.getEstrategiaEvaluacion().obtenerNombre());

        filtrarTabla();
    }

    private void filtrarTabla() {
        String busqueda = campoBusqueda != null ? campoBusqueda.getText().trim().toLowerCase() : "";
        List<Estudiante> filtrados = servicio.listar().stream()
                .filter(e -> {
                    if (!filtroActual.equals("TODOS") && !e.getResultado().equalsIgnoreCase(filtroActual)) {
                        return false;
                    }
                    if (busqueda.isEmpty()) return true;
                    return e.getId().toLowerCase().contains(busqueda)
                            || e.getApellidos().toLowerCase().contains(busqueda)
                            || e.getNombres().toLowerCase().contains(busqueda)
                            || e.getEmail().toLowerCase().contains(busqueda);
                })
                .collect(Collectors.toList());

        modeloTabla.setRowCount(0);
        for (Estudiante e : filtrados) {
            modeloTabla.addRow(new Object[]{
                    e.getId(),
                    e.getApellidos(),
                    e.getNombres(),
                    e.getEdad() + " años",
                    e.getEmail(),
                    String.format(Locale.US, "%.2f", e.getNotaP1()),
                    String.format(Locale.US, "%.2f", e.getNotaP2()),
                    String.format(Locale.US, "%.2f", e.getNotaP3()),
                    String.format(Locale.US, "%.2f", e.getPromedio()),
                    e.getResultado(),
                    "ACCIONES"
            });
        }
    }

    // ==========================================
    // 5. FORMULARIO NUEVO / EDITAR CON PROMEDIO Y RESULTADO NO EDITABLES
    // ==========================================
    private void abrirModalFormularioEstudiante(String idEdicion) {
        boolean modoEdicion = idEdicion != null;
        Estudiante actual = modoEdicion ? servicio.buscarPorId(idEdicion) : null;
        if (modoEdicion && actual == null) {
            return;
        }

        String tituloModal = modoEdicion ? "Editar Estudiante " + actual.getId() : "Registrar Nuevo Estudiante";
        JDialog dialog = new JDialog(this, tituloModal, true);
        dialog.setSize(560, 560);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(COLOR_SURFACE);
        dialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 24, 18, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 6, 6, 6);
        gbc.weightx = 0.5;

        String proximoId = servicio.previsualizarSiguienteId();
        JTextField txtId = crearCampoInput(modoEdicion ? actual.getId() : "", !modoEdicion);
        if (!modoEdicion) {
            txtId.putClientProperty("JTextField.placeholderText", "Vacío = automático (" + proximoId + ")");
        }

        JTextField txtEdad = crearCampoInput(modoEdicion ? String.valueOf(actual.getEdad()) : "", true);
        txtEdad.putClientProperty("JTextField.placeholderText", "18 a 60");

        JTextField txtApellidos = crearCampoInput(modoEdicion ? actual.getApellidos() : "", true);
        JTextField txtNombres = crearCampoInput(modoEdicion ? actual.getNombres() : "", true);

        JTextField txtEmail = crearCampoInput(modoEdicion ? actual.getEmail() : "", true);
        txtEmail.putClientProperty("JTextField.placeholderText", "usuario@dominio.edu.ec");

        JTextField txtP1 = crearCampoInput(modoEdicion ? String.format(Locale.US, "%.2f", actual.getNotaP1()) : "", true);
        JTextField txtP2 = crearCampoInput(modoEdicion ? String.format(Locale.US, "%.2f", actual.getNotaP2()) : "", true);
        JTextField txtP3 = crearCampoInput(modoEdicion ? String.format(Locale.US, "%.2f", actual.getNotaP3()) : "", true);
        txtP1.putClientProperty("JTextField.placeholderText", "0 a 20");
        txtP2.putClientProperty("JTextField.placeholderText", "0 a 20");
        txtP3.putClientProperty("JTextField.placeholderText", "0 a 20");

        // Campos calculados internamente: estrictamente NO editables por el usuario
        JTextField txtPromedioCalc = crearCampoInput(
                modoEdicion ? String.format(Locale.US, "%.2f", actual.getPromedio()) : "0.00",
                false
        );
        JTextField txtResultadoCalc = crearCampoInput(
                modoEdicion ? actual.getResultado() : "Calculado automáticamente",
                false
        );

        Runnable actualizarVistaPrevia = () -> {
            try {
                double n1 = parsearDecimal(txtP1.getText());
                double n2 = parsearDecimal(txtP2.getText());
                double n3 = parsearDecimal(txtP3.getText());
                double prom = servicio.calcularPromedioPrevia(n1, n2, n3);
                String res = servicio.determinarResultadoPrevio(prom);
                txtPromedioCalc.setText(String.format(Locale.US, "%.2f", prom));
                txtResultadoCalc.setText(res);
                txtResultadoCalc.setForeground(Estudiante.RESULTADO_APROBADO.equals(res) ? COLOR_SUCCESS_TEXT : COLOR_DANGER_TEXT);
            } catch (Exception ignored) {
                txtPromedioCalc.setText("—");
                txtResultadoCalc.setText("Ingrese notas entre 0 y 20");
                txtResultadoCalc.setForeground(COLOR_TEXT_SECONDARY);
            }
        };

        DocumentListener listenerNotas = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { actualizarVistaPrevia.run(); }
            @Override
            public void removeUpdate(DocumentEvent e) { actualizarVistaPrevia.run(); }
            @Override
            public void changedUpdate(DocumentEvent e) { actualizarVistaPrevia.run(); }
        };
        txtP1.getDocument().addDocumentListener(listenerNotas);
        txtP2.getDocument().addDocumentListener(listenerNotas);
        txtP3.getDocument().addDocumentListener(listenerNotas);

        // Fila 0: ID y Edad
        agregarParEtiquetaCampo(panel, gbc, 0, 0, 1, "ID (L00XXXXXX o vacío = auto):", txtId);
        agregarParEtiquetaCampo(panel, gbc, 1, 0, 1, "Edad (18 a 60 años):", txtEdad);

        // Fila 2: Apellidos y Nombres
        agregarParEtiquetaCampo(panel, gbc, 0, 2, 1, "Apellidos (Obligatorio):", txtApellidos);
        agregarParEtiquetaCampo(panel, gbc, 1, 2, 1, "Nombres (Obligatorio):", txtNombres);

        // Fila 4: Email ancho completo
        agregarParEtiquetaCampo(panel, gbc, 0, 4, 2, "Correo Electrónico (usuario@dominio):", txtEmail);

        // Fila 6: 3 Notas parciales en subpanel de 3 columnas
        JPanel panelNotas = new JPanel(new GridLayout(2, 3, 10, 4));
        panelNotas.setOpaque(false);
        panelNotas.add(crearEtiquetaCampo("Nota P1 (0 a 20):"));
        panelNotas.add(crearEtiquetaCampo("Nota P2 (0 a 20):"));
        panelNotas.add(crearEtiquetaCampo("Nota P3 (0 a 20):"));
        panelNotas.add(txtP1);
        panelNotas.add(txtP2);
        panelNotas.add(txtP3);

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        panel.add(panelNotas, gbc);

        // Fila 7: Promedio y Resultado (Solo lectura - Calculados internamente)
        agregarParEtiquetaCampo(panel, gbc, 0, 7, 1, "Promedio (Calculado, no editable):", txtPromedioCalc);
        agregarParEtiquetaCampo(panel, gbc, 1, 7, 1, "Resultado (>= 14 Aprobado):", txtResultadoCalc);

        // Fila 9: Mensaje de error
        JLabel lblError = new JLabel(" ");
        lblError.setFont(FONT_SUBTITLE);
        lblError.setForeground(COLOR_DANGER_TEXT);
        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        panel.add(lblError, gbc);

        // Fila 10: Botones
        JPanel accionesModal = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        accionesModal.setOpaque(false);

        JButton btnCancelar = crearBotonSecundario("Cancelar", e -> dialog.dispose());
        JButton btnGuardar = crearBotonPrimario(modoEdicion ? "Actualizar Estudiante" : "Guardar Estudiante", e -> {
            try {
                String idIngresado = txtId.getText().trim().toUpperCase();
                String apellidos = txtApellidos.getText().trim();
                String nombres = txtNombres.getText().trim();
                int edad = Integer.parseInt(txtEdad.getText().trim());
                String email = txtEmail.getText().trim();
                double n1 = parsearDecimal(txtP1.getText());
                double n2 = parsearDecimal(txtP2.getText());
                double n3 = parsearDecimal(txtP3.getText());

                if (modoEdicion) {
                    Estudiante mod = new Estudiante(actual.getId(), apellidos, nombres, edad, email, n1, n2, n3);
                    servicio.actualizar(mod);
                    dialog.dispose();
                    mostrarNotificacion("Estudiante " + actual.getId() + " actualizado correctamente.");
                } else {
                    Estudiante creado = servicio.registrarNuevo(idIngresado, apellidos, nombres, edad, email, n1, n2, n3);
                    dialog.dispose();
                    mostrarNotificacion(String.format(
                            Locale.US,
                            "Registrado con ID %s | Promedio: %.2f (%s)",
                            creado.getId(), creado.getPromedio(), creado.getResultado()
                    ));
                }
            } catch (NumberFormatException ex) {
                lblError.setText("Verifique que la edad sea entera y las tres notas sean números válidos entre 0 y 20.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                lblError.setText(ex.getMessage());
            }
        });

        accionesModal.add(btnCancelar);
        accionesModal.add(btnGuardar);

        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        panel.add(accionesModal, gbc);

        dialog.getContentPane().add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private double parsearDecimal(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new NumberFormatException("Nota vacía");
        }
        return Double.parseDouble(texto.trim().replace(',', '.'));
    }

    private JLabel crearEtiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_CARD_LABEL);
        lbl.setForeground(COLOR_TEXT_SECONDARY);
        return lbl;
    }

    private JTextField crearCampoInput(String valorInicial, boolean editable) {
        JTextField field = new JTextField(valorInicial != null ? valorInicial : "");
        field.setEditable(editable);
        field.setFont(editable ? FONT_REGULAR : FONT_REGULAR_BOLD);
        field.setPreferredSize(new Dimension(180, 34));
        field.setBackground(editable ? Color.WHITE : new Color(241, 245, 249));
        field.setForeground(editable ? COLOR_TEXT_PRIMARY : COLOR_TEXT_SECONDARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                new BordeRedondeado(COLOR_BORDER, 8),
                new EmptyBorder(4, 10, 4, 10)
        ));
        return field;
    }

    private void agregarParEtiquetaCampo(
            JPanel panel, GridBagConstraints gbc, int col, int filaBase, int anchoCols, String etiqueta, JComponent campo) {
        gbc.gridx = col;
        gbc.gridy = filaBase;
        gbc.gridwidth = anchoCols;
        gbc.insets = new Insets(6, 6, 2, 6);
        panel.add(crearEtiquetaCampo(etiqueta), gbc);

        gbc.gridy = filaBase + 1;
        gbc.insets = new Insets(0, 6, 6, 6);
        panel.add(campo, gbc);
    }

    private void confirmarYEliminar(String id) {
        int resp = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro de eliminar al estudiante con ID " + id + "?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (resp == JOptionPane.YES_OPTION) {
            try {
                if (servicio.eliminar(id)) {
                    mostrarNotificacion("Estudiante " + id + " eliminado con éxito.");
                }
            } catch (IllegalArgumentException ex) {
                mostrarError(ex.getMessage());
            }
        }
    }

    // ==========================================
    // HELPERS VISUALES COMPARTIDOS
    // ==========================================
    public static JPanel crearTarjetaBlanca() {
        JPanel card = new JPanel() {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_SURFACE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(COLOR_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        return card;
    }

    public static JButton crearBotonAccionEstilizado(
            String texto, Color bg, Color hoverBg, Color fg, Color borderCol, ActionListener accion) {
        JButton btn = new JButton(texto) {
            @Serial
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? hoverBg : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (borderCol != null) {
                    g2.setColor(borderCol);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_REGULAR_BOLD);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (accion != null) {
            btn.addActionListener(accion);
        }
        return btn;
    }

    private JButton crearBotonPrimario(String texto, ActionListener accion) {
        return crearBotonAccionEstilizado(texto, COLOR_PRIMARY_BTN, COLOR_PRIMARY_HOVER, Color.WHITE, null, accion);
    }

    private JButton crearBotonSecundario(String texto, ActionListener accion) {
        return crearBotonAccionEstilizado(texto, COLOR_SURFACE, COLOR_SECONDARY_HOVER, COLOR_TEXT_PRIMARY, COLOR_BORDER, accion);
    }

    private JButton crearBotonAcento(String texto, ActionListener accion) {
        return crearBotonAccionEstilizado(texto, COLOR_ACCENT_BTN, new Color(224, 231, 255), COLOR_ACCENT_TEXT, new Color(199, 210, 254), accion);
    }

    private void mostrarNotificacion(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Operación Exitosa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ==========================================
    // RENDERIZADORES DE CELDAS
    // ==========================================
    private class CeldaTextoRenderer extends DefaultTableCellRenderer {
        @Serial
        private static final long serialVersionUID = 1L;
        private final int indiceColumna;

        CeldaTextoRenderer(int indiceColumna) {
            this.indiceColumna = indiceColumna;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            lbl.setBorder(new EmptyBorder(0, 8, 0, 6));
            if (indiceColumna == 0) {
                lbl.setFont(new Font("Monospaced", Font.BOLD, 12));
                lbl.setForeground(COLOR_TEXT_SECONDARY);
            } else if (indiceColumna == 1 || indiceColumna == 8) {
                lbl.setFont(FONT_REGULAR_BOLD);
                lbl.setForeground(COLOR_TEXT_PRIMARY);
            } else {
                lbl.setFont(FONT_REGULAR);
                lbl.setForeground(COLOR_TEXT_PRIMARY);
            }
            if (!isSelected) {
                lbl.setBackground(row == filaResaltadaHover ? new Color(248, 250, 252) : (row % 2 == 0 ? COLOR_SURFACE : COLOR_ROW_ALT));
            }
            return lbl;
        }
    }

    private class ResultadoBadgeRenderer extends JPanel implements TableCellRenderer {
        @Serial
        private static final long serialVersionUID = 1L;
        private String estado = Estudiante.RESULTADO_NO_APROBADO;

        ResultadoBadgeRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            this.estado = value != null ? value.toString() : Estudiante.RESULTADO_NO_APROBADO;
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(row == filaResaltadaHover ? new Color(248, 250, 252) : (row % 2 == 0 ? COLOR_SURFACE : COLOR_ROW_ALT));
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean aprobado = Estudiante.RESULTADO_APROBADO.equalsIgnoreCase(estado);
            Color bgPill = aprobado ? COLOR_SUCCESS_BG : COLOR_DANGER_BG;
            Color textPill = aprobado ? COLOR_SUCCESS_TEXT : COLOR_DANGER_TEXT;

            g2.setFont(FONT_BADGE);
            FontMetrics fm = g2.getFontMetrics();
            int anchoPill = fm.stringWidth(estado) + 18;
            int altoPill = 24;
            int x = 6;
            int y = (getHeight() - altoPill) / 2;

            g2.setColor(bgPill);
            g2.fillRoundRect(x, y, anchoPill, altoPill, 12, 12);
            g2.setColor(textPill);
            g2.drawString(estado, x + 9, y + ((altoPill - fm.getHeight()) / 2) + fm.getAscent());

            g2.setColor(COLOR_BORDER);
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            g2.dispose();
        }
    }

    private class AccionesCellRenderer extends JPanel implements TableCellRenderer {
        @Serial
        private static final long serialVersionUID = 1L;

        AccionesCellRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(row == filaResaltadaHover ? new Color(248, 250, 252) : (row % 2 == 0 ? COLOR_SURFACE : COLOR_ROW_ALT));
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));

            dibujarPildora(g2, 6, (getHeight() - 26) / 2, 54, 26, "Editar", COLOR_SECONDARY_BTN, COLOR_TEXT_PRIMARY, COLOR_BORDER);
            dibujarPildora(g2, 66, (getHeight() - 26) / 2, 62, 26, "Eliminar", COLOR_DANGER_BG, COLOR_DANGER_TEXT, COLOR_DANGER_BORDER);

            g2.setColor(COLOR_BORDER);
            g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            g2.dispose();
        }

        private void dibujarPildora(Graphics2D g2, int x, int y, int w, int h, String txt, Color bg, Color fg, Color bd) {
            g2.setColor(bg);
            g2.fillRoundRect(x, y, w, h, 8, 8);
            g2.setColor(bd);
            g2.drawRoundRect(x, y, w - 1, h - 1, 8, 8);
            g2.setColor(fg);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(txt, x + (w - fm.stringWidth(txt)) / 2, y + ((h - fm.getHeight()) / 2) + fm.getAscent());
        }
    }

    private static class BordeRedondeado extends AbstractBorder {
        @Serial
        private static final long serialVersionUID = 1L;
        private final Color color;
        private final int radio;

        BordeRedondeado(Color color, int radio) {
            this.color = color;
            this.radio = radio;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.draw(new RoundRectangle2D.Float(x, y, width - 1, height - 1, radio, radio));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 8, 4, 8);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = 8;
            insets.top = insets.bottom = 4;
            return insets;
        }
    }
}
