package view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Banner gradasi lembut dengan judul aplikasi. */
final class GradientPanel extends JPanel {
    private final String judul;
    private final String subjudul;

    GradientPanel(String judul, String subjudul) {
        this.judul = judul;
        this.subjudul = subjudul;
        setPreferredSize(new Dimension(10, 76));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        g2.setPaint(new GradientPaint(0, 0, new Color(0xF3D5E2), w, 0, Tema.LATAR));
        g2.fillRect(0, 0, w, h);
        g2.setColor(Tema.GARIS);
        g2.fillRect(0, h - 1, w, 1);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g2.setColor(Tema.AKSEN_TUA);
        g2.drawString(judul, 24, 36);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g2.setColor(Tema.TEKS_REDUP);
        g2.drawString(subjudul, 25, 58);
        g2.dispose();
    }
}
