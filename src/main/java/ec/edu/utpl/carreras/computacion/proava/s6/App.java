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
        ExecutorService executor = Executors.newFixedThreadPool(8);
        List<Future<Optional<String>>> futures = new ArrayList<>();

        var path = Path.of("C:\\Users\\lcord\\Documents\\Naye/urls.csv");
        List<String> urls = Files.readAllLines(path);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(urls.size());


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

        // Medir tiempo
        long t0 = System.nanoTime();
        startGate.countDown();  // arrancan todos
        endGate.await();        // espera que terminen todos
        long elapsedMs = (System.nanoTime() - t0) / 1_000_000;

        executor.shutdown();


        // Solo esto se imprime, para tus mediciones
        System.out.println("Tiempo: " + elapsedMs + " ms");
    }
}