package ec.edu.utpl.carreras.computacion.proava.s6.util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Callable;

public class URLExpanderTask
        implements Callable<Optional<String>> {

    private HttpClient CLIENT;
    private String urlShortened;

    public URLExpanderTask(
            HttpClient CLIENT,
            String urlShortened
    ) {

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
                            .method(
                                    "HEAD",
                                    HttpRequest.BodyPublishers.noBody()
                            )
                            .build();

            HttpResponse<Void> response =
                    CLIENT.send(
                            request,
                            HttpResponse.BodyHandlers.discarding()
                    );

            // Si responde correctamente
            if (response.statusCode() == 200) {

                return Optional.of(
                        response.uri().toString()
                );
            }

        } catch (Exception e) {


        }

        return Optional.empty();
    }
}