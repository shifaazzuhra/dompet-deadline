package view;

import javax.swing.JButton;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.plaf.basic.BasicSpinnerUI;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Spinner tanggal/waktu dengan pola yang bisa diatur dan tombol panah lembut. */
final class SpinnerTanggal extends JSpinner {

    SpinnerTanggal(String pola) {
        super(new SpinnerDateModel());
        setEditor(new JSpinner.DateEditor(this, pola));
        setOpaque(false);
        setBorder(null);
        setUI(new BasicSpinnerUI() {
            @Override
            protected Component createNextButton() {
                JButton b = new TombolPanah(true);
                b.setName("Spinner.nextButton");
                installNextButtonListeners(b);
                return b;
            }

            @Override
            protected Component createPreviousButton() {
                JButton b = new TombolPanah(false);
                b.setName("Spinner.previousButton");
                installPreviousButtonListeners(b);
                return b;
            }
        });
    }

    /** Tombol kecil bentuk chip dengan segitiga naik atau turun. */
    private static final class TombolPanah extends JButton {
        private final boolean atas;
        private boolean disorot;

        TombolPanah(boolean atas) {
            this.atas = atas;
            setBorder(null);
            setFocusable(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(24, 12));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { disorot = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { disorot = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(getModel().isPressed() ? Tema.LEMBUT_TEKAN
                    : disorot ? Tema.LEMBUT_SOROT : Tema.LEMBUT);
            g2.fill(new RoundRectangle2D.Float(3, atas ? 1 : 0.5f, w - 4, h - 1.5f, 8, 8));

            double cx = w / 2.0 + 1;
            double cy = h / 2.0;
            double s = 3.5;
            Path2D p = new Path2D.Double();
            if (atas) {
                p.moveTo(cx - s, cy + s / 2);
                p.lineTo(cx + s, cy + s / 2);
                p.lineTo(cx, cy - s / 2 - 0.5);
            } else {
                p.moveTo(cx - s, cy - s / 2);
                p.lineTo(cx + s, cy - s / 2);
                p.lineTo(cx, cy + s / 2 + 0.5);
            }
            p.closePath();
            g2.setColor(Tema.AKSEN_TUA);
            g2.fill(p);
            g2.dispose();
        }
    }
}
