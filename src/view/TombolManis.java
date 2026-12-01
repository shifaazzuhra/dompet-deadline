package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/** Tombol bentuk pil dengan warna pink; berubah saat disorot, ditekan, atau dinonaktifkan. */
final class TombolManis extends JButton {
    enum Gaya { UTAMA, LEMBUT, BAHAYA }

    private final Gaya gaya;
    private boolean disorot;

    TombolManis(String teks, Gaya gaya) {
        super(teks);
        this.gaya = gaya;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        setFont(getFont().deriveFont(java.awt.Font.BOLD));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { disorot = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { disorot = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean aktif = isEnabled();
        boolean ditekan = getModel().isPressed() && aktif;
        Color latar;
        Color teks;
        Color tepi = null;
        if (!aktif) {
            latar = new Color(0xF1E9ED);
            teks = new Color(0x7F6474);
        } else if (gaya == Gaya.UTAMA) {
            latar = ditekan ? new Color(0xA33566) : disorot ? new Color(0xD2608F) : Tema.AKSEN;
            teks = Color.WHITE;
        } else if (gaya == Gaya.BAHAYA) {
            latar = ditekan ? new Color(0xF7D4D4) : disorot ? new Color(0xFBE8E8) : Color.WHITE;
            teks = Tema.MERAH;
            tepi = Tema.MERAH;
        } else {
            latar = ditekan ? Tema.LEMBUT_TEKAN : disorot ? Tema.LEMBUT_SOROT : Tema.LEMBUT;
            teks = Tema.AKSEN_TUA;
            tepi = Tema.TEPI_LEMBUT;
        }

        int w = getWidth();
        int h = getHeight();
        RoundRectangle2D pil = new RoundRectangle2D.Float(0.5f, 0.5f, w - 2, h - 2, h, h);
        g2.setColor(latar);
        g2.fill(pil);
        if (tepi != null) {
            g2.setColor(tepi);
            g2.draw(pil);
        }
        if (isFocusOwner() && aktif) {
            g2.setColor(Tema.AKSEN_TUA);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                    new float[] {2f, 2f}, 0f));
            g2.draw(new RoundRectangle2D.Float(3.5f, 3.5f, w - 8, h - 8, h - 6, h - 6));
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(getText())) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.setColor(teks);
        BasicGraphicsUtils.drawStringUnderlineCharAt(g2, getText(), getDisplayedMnemonicIndex(), x, y);
        g2.dispose();
    }
}
