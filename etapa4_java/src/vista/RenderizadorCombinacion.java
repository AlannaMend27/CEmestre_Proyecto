package vista;

import modelo.Combinacion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

/** Dibuja cada fila de la lista: franja verde o roja, titulo, estado y un resumen. */
final class RenderizadorCombinacion extends JPanel implements ListCellRenderer<Combinacion> {
    private final JLabel titulo = new JLabel();
    private final JLabel estado = new JLabel();
    private final JLabel resumen = new JLabel();
    private Color franja = Estilo.VERDE;

    RenderizadorCombinacion() {
        setLayout(new BorderLayout(0, 3));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 12));
        titulo.setFont(Estilo.SUBTITULO);
        titulo.setForeground(Estilo.TEXTO);
        estado.setFont(Estilo.PEQUENA.deriveFont(java.awt.Font.BOLD));
        resumen.setFont(Estilo.PEQUENA);
        resumen.setForeground(Estilo.TEXTO_SUAVE);

        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(titulo, BorderLayout.WEST);
        arriba.add(estado, BorderLayout.EAST);
        add(arriba, BorderLayout.NORTH);
        add(resumen, BorderLayout.CENTER);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Combinacion> lista, Combinacion c,
                                                  int indice, boolean seleccionada, boolean foco) {
        franja = c.cumple() ? Estilo.VERDE : Estilo.ROJO;
        titulo.setText("Combinación " + c.getId());
        estado.setText(c.cumple() ? "Válida" : "Rechazada");
        estado.setForeground(franja);
        resumen.setText(c.getCreditosTotales() + " créditos  ·  "
                + (c.cumple() ? "cumple las reglas" : "regla: " + c.getRazon().regla()));
        setBackground(seleccionada ? Estilo.SELECCION : Color.WHITE);
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(franja);
        g.fillRect(0, 0, 5, getHeight());
        g.setColor(Estilo.BORDE);
        g.drawLine(5, getHeight() - 1, getWidth(), getHeight() - 1);
    }
}