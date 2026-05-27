package ec.edu.utpl.carreras.computacion.proava.s6.util;

import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Callable;

public class URLExpanderTask implements Callable<Optional<String>> {

    private final HttpClient CLIENT;
    private final String urlShortened;

    // acumuladores para medición
    public static long totalW = 0;
    public static long totalC = 0;
    public static int count = 0;

    public URLExpanderTask(HttpClient CLIENT, String urlShortened) {
        this.CLIENT = CLIENT;
        this.urlShortened = urlShortened;
    }

    @Override
    public Optional<String> call() {

        try {
            HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(urlShortened))
                            .timeout(Duration.ofSeconds(5))
                            .method("HEAD", HttpRequest.BodyPublishers.noBody())
                            .build();

            // =====================
            // W (WORK - HTTP TIME)
            // =====================
            long wStart = System.nanoTime();

            HttpResponse<Void> response =
                    CLIENT.send(request, HttpResponse.BodyHandlers.discarding());

            long wEnd = System.nanoTime();

            long wTime = wEnd - wStart;

            // =====================
            // C (COMPUTATION TIME)
            // =====================
            long cStart = System.nanoTime();

            Optional<String> result = Optional.empty();

            if (response.statusCode() == 200) {
                result = Optional.of(response.uri().toString());
            }

            long cEnd = System.nanoTime();

            long cTime = cEnd - cStart;

            // acumulación global
            synchronized (URLExpanderTask.class) {
                totalW += wTime;
                totalC += cTime;
                count++;
            }

            return result;

        } catch (Exception e) {
            return Optional.empty();
        }
    }
}