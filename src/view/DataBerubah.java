package view;

import java.util.ArrayList;
import java.util.List;

/** Pemberitahuan sederhana: layar yang mengubah data memanggil umumkan(), layar lain memuat ulang. */
final class DataBerubah {
    private static final List<Runnable> PENDENGAR = new ArrayList<>();

    private DataBerubah() { }

    static void dengar(Runnable aksi) {
        PENDENGAR.add(aksi);
    }

    static void umumkan() {
        for (Runnable aksi : new ArrayList<>(PENDENGAR)) {
            aksi.run();
        }
    }
}
