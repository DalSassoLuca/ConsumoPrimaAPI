package org.example;

import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class API {
    private final String BASE_URL = "https://pokeapi.co/api/v2/";
    private HttpClient client;

    public API() {
        this.client = HttpClient.newHttpClient();
    }

    public Pokemon getPokemonByName(String name) throws IOException, InterruptedException {
        String encodedName = URLEncoder.encode(name.trim().toLowerCase(), StandardCharsets.UTF_8);
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .GET()
                .uri(URI.create(BASE_URL + "pokemon/" + encodedName))
                .header("Accept", "application/json")
                .build();

        HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        if(httpResponse.statusCode() != 200) {
            throw new IOException("PokéAPI ha risposto con HTTP " + httpResponse.statusCode());
        }

        return new Gson().fromJson(httpResponse.body(), Pokemon.class);

    }
}
