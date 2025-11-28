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
    private static final int MAX_RETRIES = 3;
    private static final long INITIAL_RETRY_DELAY_MS = 100;

    public static String startGA(String gaParametersAsJson) throws IOException, InterruptedException {
        String remote = ConnectionScreen.getInstance().getRemote();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(remote + "/ga/api/start"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gaParametersAsJson))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to start GA session. Server responded with: " + response.statusCode() + " " + response.body());
        }

        String responseBody = response.body();
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\"sessionID\"\\s*:\\s*\"([^\"]+)\"");
        java.util.regex.Matcher matcher = pattern.matcher(responseBody);

        if (matcher.find()) {
            return matcher.group(1);
        } else {
            throw new IOException("sessionID not found in response: " + responseBody);
        }
    }

    public static BitMapImage nextGA(String sessionID) throws IOException, InterruptedException {
        return executeWithRetry(() -> fetchNextGA(sessionID));
    }

    private static BitMapImage fetchNextGA(String sessionID) throws IOException, InterruptedException {
        String remote = ConnectionScreen.getInstance().getRemote();
        String jsonBody = "{\"sessionID\":\"" + sessionID + "\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(remote + "/ga/api/next"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Failed to get next GA step. Server responded with: " + response.statusCode() + " " + response.body());
        }

        int[][][] rgb = Util.parse3DArray(response.body());
        return new BitMapImage(rgb);
    }

    private static <T> T executeWithRetry(RetryableOperation<T> operation) throws IOException, InterruptedException {
        IOException lastException = null;

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            try {
                return operation.execute();
            } catch (IOException e) {
                lastException = e;

                // Only retry on 404 (session not found)
                if (e.getMessage().contains("404") && attempt < MAX_RETRIES - 1) {
                    long delay = INITIAL_RETRY_DELAY_MS * (long) Math.pow(2, attempt);
                    System.err.println("Retrying in " + delay + "ms (attempt " + (attempt + 1) + "/" + MAX_RETRIES + "): " + e.getMessage());
                    Thread.sleep(delay);
                } else {
                    throw e; // Non-404 error or last attempt
                }
            }
        }

        throw lastException;
    }

    @FunctionalInterface
    private interface RetryableOperation<T> {
        T execute() throws IOException, InterruptedException;
    }

    public static void stopGA(String sessionID) {
        String remote = ConnectionScreen.getInstance().getRemote();
        String jsonBody = "{\"sessionID\":\"" + sessionID + "\"}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(remote + "/ga/api/stop"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }
}