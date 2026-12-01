import repository.Database;
import view.MainFrame;
import view.Tema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

/** Titik masuk aplikasi Dompet Deadline. */
public class Main {
    public static void main(String[] args) {
        try {
            Database.init();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Database tidak bisa dibuka:\n" + e.getMessage(),
                    "Dompet Deadline", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            Tema.terapkan();
            new MainFrame().setVisible(true);
        });
    }
}
