package view;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/** Menjalankan pekerjaan berat (akses database) di luar EDT agar jendela tidak membeku. */
final class Background {
    private Background() { }

    static <T> void jalankan(Callable<T> kerja, Consumer<T> berhasil, Consumer<Exception> gagal) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return kerja.call();
            }

            @Override
            protected void done() {
                try {
                    berhasil.accept(get());
                } catch (ExecutionException e) {
                    Throwable sebab = e.getCause();
                    gagal.accept(sebab instanceof Exception ? (Exception) sebab : new Exception(sebab));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
