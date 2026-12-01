package view;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Jendela utama: banner, tab Dashboard, Transaksi, Tugas, dan Grafik, serta menu dan pengingat. */
public class MainFrame extends JFrame {
    private final Pengingat pengingat = new Pengingat(this);

    public MainFrame() {
        super("Dompet Deadline");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Tema.LATAR);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", new DashboardPanel());
        tabs.addTab("Transaksi", new TransaksiPanel());
        tabs.addTab("Tugas", new TugasPanel());
        tabs.addTab("Grafik", new GrafikPanel());
        tabs.addChangeListener(e -> aturTombolUtama(tabs.getSelectedComponent()));

        setJMenuBar(buatMenu());
        add(buatBanner(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        aturTombolUtama(tabs.getSelectedComponent());

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { pengingat.berhenti(); }
        });
        pengingat.mulai();

        setMinimumSize(new Dimension(1040, 640));
        setSize(1260, 780);
        setLocationRelativeTo(null);
    }

    /** Tombol yang aktif saat Enter ditekan mengikuti tab yang sedang dibuka. */
    private void aturTombolUtama(Component aktif) {
        getRootPane().setDefaultButton(aktif instanceof TombolUtama ? ((TombolUtama) aktif).getTombolUtama() : null);
    }

    static JComponent buatBanner() {
        return new GradientPanel("Dompet Deadline",
                "Atur uang dan tenggat tugas kuliah dalam satu tempat");
    }

    private JMenuBar buatMenu() {
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("File");
        file.setMnemonic('F');
        JMenuItem ekspor = new JMenuItem("Ekspor Transaksi ke CSV...");
        ekspor.setMnemonic('E');
        ekspor.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, KeyEvent.CTRL_DOWN_MASK));
        ekspor.addActionListener(e -> EksporCsv.jalankan(this));
        JMenuItem keluar = new JMenuItem("Keluar");
        keluar.setMnemonic('K');
        keluar.addActionListener(e -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));
        file.add(ekspor);
        file.addSeparator();
        file.add(keluar);

        JMenu bantuan = new JMenu("Bantuan");
        bantuan.setMnemonic('B');
        JMenuItem tentang = new JMenuItem("Tentang Dompet Deadline");
        tentang.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Dompet Deadline\nAplikasi keuangan dan tenggat tugas untuk mahasiswa.",
                "Tentang", JOptionPane.INFORMATION_MESSAGE));
        bantuan.add(tentang);

        bar.add(file);
        bar.add(bantuan);
        return bar;
    }
}
