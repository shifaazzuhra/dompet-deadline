package view;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Gaya tabel yang dipakai bersama: baris selang-seling, header lembut, panah urutan. */
final class TabelGaya {
    private TabelGaya() { }

    /** Pengaturan umum tabel dengan pengurutan kolom. */
    static void atur(JTable tabel) {
        tabel.setAutoCreateRowSorter(true);
        tabel.setRowHeight(30);
        tabel.setFillsViewportHeight(true);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        SelRenderer biasa = new SelRenderer(SwingConstants.LEFT);
        tabel.setDefaultRenderer(String.class, biasa);
        tabel.setDefaultRenderer(LocalDate.class, biasa);
        tabel.setDefaultRenderer(LocalDateTime.class, biasa);
        tabel.setDefaultRenderer(Long.class, new SelRenderer(SwingConstants.RIGHT));

        JTableHeader header = tabel.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer());
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(10, 36));
    }

    static void aturLebar(JTable tabel, int[] lebar, int[] minimal) {
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
            tabel.getColumnModel().getColumn(i).setMinWidth(minimal[i]);
        }
    }

    /** Renderer baris tabel: selang-seling putih dan pink sangat muda, baris terpilih lebih pekat. */
    static class SelRenderer extends DefaultTableCellRenderer {
        private final int rata;

        SelRenderer(int rata) {
            this.rata = rata;
        }

        String teks(JTable t, int baris, Object nilai) {
            if (nilai instanceof LocalDate) return Format.tanggal((LocalDate) nilai);
            if (nilai instanceof LocalDateTime) return Format.tanggalWaktu((LocalDateTime) nilai);
            if (nilai instanceof Long) return Format.rupiah((Long) nilai);
            return nilai == null ? "" : nilai.toString();
        }

        Color warna(JTable t, int baris, Object nilai) {
            return Tema.TEKS;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                                                       boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, dipilih, false, baris, kolom);
            setText(teks(t, baris, nilai));
            setHorizontalAlignment(rata);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setBackground(dipilih ? Tema.SELEKSI : (baris % 2 == 0 ? Color.WHITE : Tema.ZEBRA));
            setForeground(warna(t, baris, nilai));
            return this;
        }
    }

    /** Header tabel dengan panah urutan. */
    static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean dipilih,
                                                       boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(t, nilai, false, false, baris, kolom);
            setOpaque(true);
            setBackground(Tema.HEADER);
            setForeground(Tema.AKSEN_TUA);
            setFont(t.getTableHeader().getFont().deriveFont(Font.BOLD));
            setHorizontalAlignment(SwingConstants.LEFT);
            setHorizontalTextPosition(SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, Tema.SELEKSI),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            Icon panah = null;
            RowSorter<?> sorter = t.getRowSorter();
            if (sorter != null && !sorter.getSortKeys().isEmpty()) {
                RowSorter.SortKey kunci = sorter.getSortKeys().get(0);
                if (kunci.getSortOrder() != SortOrder.UNSORTED
                        && kunci.getColumn() == t.convertColumnIndexToModel(kolom)) {
                    panah = new PanahUrut(kunci.getSortOrder() == SortOrder.ASCENDING);
                }
            }
            setIcon(panah);
            return this;
        }
    }

    private static class PanahUrut implements Icon {
        private final boolean naik;

        PanahUrut(boolean naik) {
            this.naik = naik;
        }

        @Override public int getIconWidth() { return 14; }
        @Override public int getIconHeight() { return 8; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.AKSEN_TUA);
            int[] px = {x + 3, x + 11, x + 7};
            int[] py = naik ? new int[] {y + 7, y + 7, y} : new int[] {y, y, y + 7};
            g2.fillPolygon(px, py, 3);
            g2.dispose();
        }
    }
}
