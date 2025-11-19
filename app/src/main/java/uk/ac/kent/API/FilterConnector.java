package uk.ac.kent.API;

import uk.ac.kent.gen.BitMapImage;
import uk.ac.kent.GA.utils.Util;
import uk.ac.kent.application.panels.ConnectionScreen;



import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class FilterConnector {

    public static final String FILTER_GRAYSCALE = "grayscale";
    public static final String FILTER_INVERT = "invert";
    public static final String FILTER_SMOOTH_SOFT = "smoothSoft";
    public static final String FILTER_SMOOTH_MEDIUM = "smoothMedium";
    public static final String FILTER_SMOOTH_HARD = "smoothHard";
    public static final String FILTER_RED_REBALANCE = "redRebalance";
    public static final String FILTER_GREEN_REBALANCE = "greenRebalance";
    public static final String FILTER_BLUE_REBALANCE = "blueRebalance";
    public static final String FILTER_RED_ONTO_GREEN = "redOntoGreen";
    public static final String FILTER_GREEN_ONTO_BLUE = "greenOntoBlue";
    public static final String FILTER_BLUE_ONTO_RED = "blueOntoRed";
    public static final String FILTER_HUE_ONTO_SATURATION = "hueOntoSaturation";
    public static final String FILTER_SATURATION_ONTO_LIGHTNESS = "saturationOntoLightness";
    public static final String FILTER_LIGHTNESS_ONTO_HUE = "lightnessOntoHue";
    private static final HttpClient client = HttpClient.newHttpClient();

    public static BitMapImage requestFilter(String type, BitMapImage image) throws IOException, InterruptedException {

        String remote = ConnectionScreen.getInstance().getRemote();

        String imageJson = Util.arrayToJson(image.getRgb());

        String jsonBody = String.format("{\"image\":%s}", imageJson);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(remote + "/gen/api/filter/" + type.toLowerCase())) // type in the URL
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        String imageString = response.body();

        int[][][] rgb = Util.parse3DArray(imageString);

        return new BitMapImage(rgb);
    }

}
