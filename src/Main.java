import model.Kategori;
import repository.Database;
import repository.KategoriRepository;

/** Titik masuk aplikasi. Untuk sekarang hanya mengecek database; UI menyusul. */
public class Main {
    public static void main(String[] args) {
        try {
            Database.init();
            System.out.println("Database siap. Kategori:");
            for (Kategori k : new KategoriRepository().findAll()) {
                System.out.println(" - " + k.getNama() + " (" + k.getJenis() + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
