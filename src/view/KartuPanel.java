package view;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/** Panel putih dengan sudut membulat dan tepi pink lembut. */
final class KartuPanel extends JPanel {

    KartuPanel(LayoutManager layout, int padding) {
        super(layout);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D bentuk = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 2, getHeight() - 2, 26, 26);
        g2.setColor(java.awt.Color.WHITE);
        g2.fill(bentuk);
        g2.setColor(Tema.GARIS);
        g2.draw(bentuk);
        g2.dispose();
        super.paintComponent(g);
    }
}
