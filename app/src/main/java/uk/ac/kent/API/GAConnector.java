package uk.ac.kent.API;

import uk.ac.kent.gen.BitMapImage;
import uk.ac.kent.GA.utils.Util;
import uk.ac.kent.application.panels.ConnectionScreen;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class GAConnector {

    private static final HttpClient client = HttpClient.newHttpClient();

    public static String startGA(String gaParametersAsJson) throws IOException, InterruptedException {
        String remote = ConnectionScreen.getInstance().getRemote();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(remote + "/ga/start"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gaParametersAsJson))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to start GA session. Server responded with: " + response.statusCode() + " " + response.body());
        }

        String responseBody = response.body();
        String search = "\"sessionID\": \"";
        int start = responseBody.indexOf(search) + search.length();
        int end = responseBody.indexOf("\"", start);
        return responseBody.substring(start, end);
    }

    public static BitMapImage nextGA(String sessionID) throws IOException, InterruptedException {
        String remote = ConnectionScreen.getInstance().getRemote();
        String jsonBody = "{\"sessionID\":\"" + sessionID + "\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(remote + "/ga/next"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if(response.statusCode() != 200) {
            throw new IOException("Failed to get next GA step. Server responded with: " + response.statusCode() + " " + response.body());
        }

        int[][][] rgb = Util.parse3DArray(response.body());
        return new BitMapImage(rgb);
    }

    public static void stopGA(String sessionID) throws IOException, InterruptedException {
        String remote = ConnectionScreen.getInstance().getRemote();
        String jsonBody = "{\"sessionID\":\"" + sessionID + "\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(remote + "/ga/stop"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }
}