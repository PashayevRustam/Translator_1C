package az.translator;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class TestGoogleApi {

    private static final String API_KEY =
            "AIzaSyCH18gyCDmNzT5Z9Y2-CcqodIfnB4EQQUY";

    public static void main(String[] args)
            throws IOException, InterruptedException {

        String text = URLEncoder.encode("Банки", StandardCharsets.UTF_8);

        String url =
                "https://translation.googleapis.com/language/translate/v2"
                        + "?key=" + API_KEY
                        + "&q=" + text
                        + "&source=ru"
                        + "&target=az"
                        + "&format=text";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println(response.statusCode());

        System.out.println(response.body());

    }

}