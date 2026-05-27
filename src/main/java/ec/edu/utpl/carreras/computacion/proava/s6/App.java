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
        List<Future<Optional<String>>> futures = new ArrayList<>();

        var path = Path.of("C:\\Users\\lcord\\Documents\\Naye/urls.csv");

        // =========================
        // TIEMPO TOTAL INICIO
        // =========================
        long tTotalInicio = System.nanoTime();

        // ---- SECCIÓN SECUENCIAL (lectura) ----
        List<String> urls = Files.readAllLines(path);

        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(urls.size());

        // =========================
        // TIEMPO PARALELO INICIO
        // =========================
        long tParInicio = System.nanoTime();

        for (String url : urls) {
            futures.add(executor.submit(() -> {
                startGate.await();
                try {
                    var result = new URLExpanderTask(CLIENT, url).call();
                    result.ifPresent(System.out::println);
                    return result;
                } finally {
                    endGate.countDown();
                }
            }));
        }

        startGate.countDown();  // arrancan todos
        endGate.await();        // espera que terminen todos

        // =========================
        // TIEMPO PARALELO FIN
        // =========================
        long tParFin = System.nanoTime();

        executor.shutdown();

        // ---- (opcional) otra sección secuencial ----
        List<Optional<String>> resultados = futures.stream()
                .map(f -> {
                    try {
                        return f.get();
                    } catch (Exception e) {
                        return Optional.<String>empty();
                    }
                })
                .toList();

        // =========================
        // TIEMPO TOTAL FIN
        // =========================
        long tTotalFin = System.nanoTime();

        // =========================
        // CÁLCULOS
        // =========================
        double tTotal = (tTotalFin - tTotalInicio) / 1e6; // ms
        double tPar   = (tParFin - tParInicio) / 1e6;     // ms

        double P = tPar / tTotal;

        System.out.println("Tiempo total (ms): " + tTotal);
        System.out.println("Tiempo paralelo (ms): " + tPar);
        System.out.printf("P = %.4f%n", P);
    }
}