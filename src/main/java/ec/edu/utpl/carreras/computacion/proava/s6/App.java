package ec.edu.utpl.carreras.computacion.proava.s6;

import ec.edu.utpl.carreras.computacion.proava.s6.util.URLExpanderTask;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;

public class App {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();

    public static void main(String[] args) throws Exception {

        ExecutorService executor = Executors.newFixedThreadPool(1024);

        var path = Path.of("C:\\Users\\lcord\\Documents\\Naye/urls.csv");
        List<String> urls = Files.readAllLines(path);

        // asegurar mínimo 20
        if (urls.size() < 20) {
            throw new IllegalArgumentException("Se requieren al menos 20 URLs");
        }

        List<Future<Optional<String>>> futures = new ArrayList<>();

        long t0 = System.nanoTime();

        for (String url : urls) {
            futures.add(executor.submit(new URLExpanderTask(CLIENT, url)));
        }

        // esperar todos
        for (Future<Optional<String>> f : futures) {
            f.get();
        }

        long t1 = System.nanoTime();

        executor.shutdown();

        // =====================
        // PROMEDIOS W y C
        // =====================
        double avgW = URLExpanderTask.totalW / (double) URLExpanderTask.count / 1e6;
        double avgC = URLExpanderTask.totalC / (double) URLExpanderTask.count / 1e6;

        double totalTime = (t1 - t0) / 1e6;

        System.out.println("===== RESULTADOS =====");
        System.out.println("URLs procesadas: " + URLExpanderTask.count);
        System.out.println("Tiempo total (ms): " + totalTime);
        System.out.println("W promedio (ms): " + avgW);
        System.out.println("C promedio (ms): " + avgC);
    }
}