package uk.ac.kent.API;

import uk.ac.kent.gen.BitMapImage;
import uk.ac.kent.GA.utils.Util;
import uk.ac.kent.application.panels.ConnectionScreen;


import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class GenerationConnector {

    public static final String RANDOM_BITMAP = "randomBitmap";
    public static final String RANDOM_COLOUR = "randomColour";

    public static BitMapImage requestGeneration(String type, int height, int width) throws IOException, InterruptedException {

        String remote = ConnectionScreen.getInstance().getRemote();
        String url = remote + "/gen/api/generate/"+ type + "?height=" + height + "&width=" + width;
        HttpResponse<String> response;
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        }

        int[][][] rgb = Util.parse3DArray(response.body());
        return new BitMapImage(rgb);
    }
}
