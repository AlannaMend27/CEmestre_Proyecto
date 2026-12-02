package vista;

import controlador.ListaCombinaciones;
import criterios.CriterioOrden;
import criterios.FabricaCriterios;
import modelo.Combinacion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;

/**
 * Ventana principal: arriba el selector de criterio y el filtro, a la izquierda la lista de
 * combinaciones y a la derecha el horario de la combinacion elegida.
 * Solo habla con ListaCombinaciones: no ordena ni valida nada por su cuenta.
 */
public final class VentanaPrincipal extends JFrame {
    private final ListaCombinaciones lista;
    private final DefaultListModel<Combinacion> modelo = new DefaultListModel<>();
    private final JList<Combinacion> listaVista = new JList<>(modelo);
    private final JComboBox<CriterioOrden> selectorCriterio =
            new JComboBox<>(FabricaCriterios.criteriosDisponibles().toArray(new CriterioOrden[0]));
    private final JComboBox<String> selectorFiltro =
            new JComboBox<>(new String[] {"Todas", "Válidas", "Rechazadas"});
    private final JLabel tituloLista = new JLabel();
    private final JLabel tituloDetalle = new JLabel();
    private final JLabel razonDetalle = new JLabel();
    private final PanelHorario panelHorario = new PanelHorario();

    public VentanaPrincipal(ListaCombinaciones lista) {
        super("CEmestre · Constructor de horarios");
        this.lista = lista;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Estilo.FONDO);
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(14, 14, 14, 14));
        setLayout(new BorderLayout(12, 12));

        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(crearPanelLista(), BorderLayout.WEST);
        add(crearPanelHorario(), BorderLayout.CENTER);

        conectarEventos();
        lista.setCriterio((CriterioOrden) selectorCriterio.getSelectedItem());
        refrescarLista();

        setSize(1260, 760);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
    }

    // ---------- construccion de la ventana ----------

    private JPanel crearBarraSuperior() {
        JLabel titulo = new JLabel("CEmestre");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Estilo.TEXTO);
        JLabel subtitulo = new JLabel("Horarios de matrícula");
        subtitulo.setFont(Estilo.NORMAL);
        subtitulo.setForeground(Estilo.TEXTO_SUAVE);

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izquierda.setOpaque(false);
        izquierda.add(titulo);
        izquierda.add(subtitulo);

        selectorCriterio.setFont(Estilo.NORMAL);
        selectorCriterio.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object valor, int i, boolean sel, boolean foco) {
                super.getListCellRendererComponent(l, valor, i, sel, foco);
                setText(((CriterioOrden) valor).nombre());
                return this;
            }
        });
        selectorFiltro.setFont(Estilo.NORMAL);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setOpaque(false);
        derecha.add(etiqueta("Mostrar"));
        derecha.add(selectorFiltro);
        derecha.add(etiqueta("Ordenar por"));
        derecha.add(selectorCriterio);

        JPanel barra = crearTarjeta(new BorderLayout());
        barra.add(izquierda, BorderLayout.WEST);
        barra.add(derecha, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearPanelLista() {
        tituloLista.setFont(Estilo.SUBTITULO);
        tituloLista.setForeground(Estilo.TEXTO);
        tituloLista.setBorder(new EmptyBorder(0, 4, 8, 0));

        listaVista.setCellRenderer(new RenderizadorCombinacion());
        listaVista.setFixedCellHeight(62);
        listaVista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(listaVista);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));

        JPanel panel = crearTarjeta(new BorderLayout());
        panel.setPreferredSize(new Dimension(340, 0));
        panel.add(tituloLista, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelHorario() {
        tituloDetalle.setFont(Estilo.SUBTITULO.deriveFont(16f));
        tituloDetalle.setForeground(Estilo.TEXTO);
        razonDetalle.setFont(Estilo.NORMAL);

        JPanel info = new JPanel(new BorderLayout(0, 4));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(0, 4, 10, 0));
        info.add(tituloDetalle, BorderLayout.NORTH);
        info.add(razonDetalle, BorderLayout.CENTER);

        JPanel panel = crearTarjeta(new BorderLayout());
        panel.add(info, BorderLayout.NORTH);
        // el horario va dentro de un scroll: si la ventana es baja, se desplaza en vez de recortar los bloques
        JScrollPane scrollHorario = new JScrollPane(panelHorario);
        scrollHorario.setBorder(BorderFactory.createEmptyBorder());
        scrollHorario.getViewport().setBackground(Color.WHITE);
        scrollHorario.getVerticalScrollBar().setUnitIncrement(24);
        panel.add(scrollHorario, BorderLayout.CENTER);
        return panel;
    }

    /** Un panel blanco con borde fino, que es la "tarjeta" que usa toda la interfaz. */
    private static JPanel crearTarjeta(BorderLayout layout) {
        JPanel tarjeta = new JPanel(layout);
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE), new EmptyBorder(12, 12, 12, 12)));
        return tarjeta;
    }

    private static JLabel etiqueta(String texto) {
        JLabel e = new JLabel(texto);
        e.setFont(Estilo.NORMAL);
        e.setForeground(Estilo.TEXTO_SUAVE);
        return e;
    }

    // ---------- comportamiento ----------

    private void conectarEventos() {
        selectorCriterio.addActionListener(e -> {
            lista.setCriterio((CriterioOrden) selectorCriterio.getSelectedItem());
            refrescarLista();
        });
        selectorFiltro.addActionListener(e -> refrescarLista());
        listaVista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalle(listaVista.getSelectedValue());
            }
        });
    }

    /** Vuelve a llenar la lista segun el filtro y el criterio actuales, conservando la seleccion. */
    private void refrescarLista() {
        Combinacion anterior = listaVista.getSelectedValue();
        List<Combinacion> visibles = switch (selectorFiltro.getSelectedIndex()) {
            case 1 -> lista.getValidas();
            case 2 -> lista.getRechazadas();
            default -> lista.getTodas();
        };
        modelo.clear();
        modelo.addAll(visibles);
        tituloLista.setText("Combinaciones (" + visibles.size() + ")");
        if (anterior != null && visibles.contains(anterior)) {
            listaVista.setSelectedValue(anterior, true);
        } else if (!visibles.isEmpty()) {
            listaVista.setSelectedIndex(0);
        }
    }

    /** Muestra el horario y la razon de la combinacion elegida (null = ninguna elegida). */
    private void mostrarDetalle(Combinacion c) {
        panelHorario.setCombinacion(c);
        if (c == null) {
            tituloDetalle.setText(" ");
            razonDetalle.setText(" ");
            return;
        }
        tituloDetalle.setText("Combinación " + c.getId() + "  ·  " + c.getCreditosTotales()
                + " créditos  ·  " + c.getGrupos().size() + " cursos");
        razonDetalle.setForeground(c.cumple() ? Estilo.VERDE : Estilo.ROJO);
        razonDetalle.setText((c.cumple() ? "Válida: " : "Rechazada: ") + c.getRazon().describir());
    }
}