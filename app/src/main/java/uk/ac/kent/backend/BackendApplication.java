package uk.ac.kent.backend;

import uk.ac.kent.gen.ImageGenerator;
import uk.ac.kent.GA.crossover.CrossoverFunction;
import uk.ac.kent.GA.fitness.FitnessFunction;
import uk.ac.kent.GA.fitness.adjustment.NormalisationAdjustment;
import uk.ac.kent.gen.GenerationFunction;
import uk.ac.kent.gen.RandomColorGeneration;
import uk.ac.kent.GA.GeneticAlgorithm;

import uk.ac.kent.GA.mutation.MutationFunction;
import uk.ac.kent.GA.selection.SelectionFunction;
import uk.ac.kent.gen.BitMapImage;
import uk.ac.kent.GA.utils.Util;
import uk.ac.kent.gen.ImageUtils;
import uk.ac.kent.GA.GABuilder;
import uk.ac.kent.GA.GAFactory;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;



import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;
@Deprecated(forRemoval = true)
public class BackendApplication {

    private static final Map<String, GeneticAlgorithm> activeGASessions  = new ConcurrentHashMap<>();

    public static void main(String[] args) throws IOException {
        int portNumber = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(portNumber), 0);

        // Assign handlers to endpoints
        server.createContext("/", new RootHandler());
        server.createContext("/generate", new GenerationHandler());
        server.createContext("/filter", new FilterHandler());
        server.createContext("/ga/start", new GAStartHandler());
        server.createContext("/ga/next", new GANextHandler());
        server.createContext("/ga/stop", new GAStopHandler());

        server.setExecutor(null);
        server.start();

        System.out.println("Server started on http://localhost:" + portNumber);
    }

    static class RootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "<!DOCTYPE html>\n" + // TODO: move to a separate html file
                    "<html lang=\"en\">\n" +
                    "<head>\n" +
                    "  <title>Imogene API</title>\n" +
                    "</head>\n" +
                    "<body>\n" +
                    "\t<p>\n" +
                    "\t\tWelcome to Imogene API.\n" +
                    "\t</p>\n" +
                    "</body>\n" +
                    "</html>";
            exchange.sendResponseHeaders(200, response.getBytes().length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response.getBytes());
            }
        }
    }

    static class GenerationHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if (!"GET".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1); // Method not allowed
                    return;
                }

                // Parse query parameters
                Map<String, String> params = Util.queryToMap(exchange.getRequestURI().getQuery());
                int height = Integer.parseInt(params.getOrDefault("height", "0"));
                int width = Integer.parseInt(params.getOrDefault("width", "0"));
                String type = params.getOrDefault("type", "");

                BitMapImage image = new BitMapImage(width, height);

                if(type.equalsIgnoreCase("randomBitmap"))
                    image = ImageGenerator.randomPixels(height, width);

                if(type.equalsIgnoreCase("randomColour"))
                    image = (new RandomColorGeneration()).generate(height, width).getImage();


                String json = Util.arrayToJson(image.getRgb());
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, json.getBytes().length);

                OutputStream os = exchange.getResponseBody();
                os.write(json.getBytes());
                os.close();


            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
            }
        }
    }

    static class FilterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if (!"POST".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1); // Method not allowed
                    return;
                }

                // Read request body
                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                String type = extractJsonValue(body, "type");

                String imageString = extractJsonValue(body, "image");

                int[][][] rgb = Util.parse3DArray(imageString);
                BitMapImage image = new BitMapImage(rgb);

                if(type.equalsIgnoreCase("grayscale"))
                    image = ImageUtils.grayscale(image);

                if(type.equalsIgnoreCase("invert"))
                    image = ImageUtils.invert(image);

                if(type.equalsIgnoreCase("smoothSoft"))
                    image = ImageUtils.smoothFilter(image, 0.8, 0.025);

                if(type.equalsIgnoreCase("smoothMedium"))
                    image = ImageUtils.smoothFilter(image, 0.5, 0.0625);

                if(type.equalsIgnoreCase("smoothHard"))
                    image = ImageUtils.smoothFilter(image, 0.2, 0.1);

                if(type.equalsIgnoreCase("redRebalance"))
                    image = ImageUtils.rgbBalancing(image, 0.6, 0.2, 0.2);

                if(type.equalsIgnoreCase("greenRebalance"))
                    image = ImageUtils.rgbBalancing(image, 0.2, 0.6, 0.2);

                if(type.equalsIgnoreCase("blueRebalance"))
                    image = ImageUtils.rgbBalancing(image, 0.2, 0.2, 0.6);

                if(type.equalsIgnoreCase("redOntoGreen"))
                    image = ImageUtils.spectralProjection(image, "Red", "Green");

                if(type.equalsIgnoreCase("greenOntoBlue"))
                    image = ImageUtils.spectralProjection(image, "Green", "Blue");

                if(type.equalsIgnoreCase("blueOntoRed"))
                    image = ImageUtils.spectralProjection(image, "Blue", "Red");

                if(type.equalsIgnoreCase("hueOntoSaturation"))
                    image = ImageUtils.spectralProjection(image, "Hue", "Saturation");

                if(type.equalsIgnoreCase("saturationOntoLightness"))
                    image = ImageUtils.spectralProjection(image, "Saturation", "Lightness" );

                if(type.equalsIgnoreCase("lightnessOntoHue"))
                    image = ImageUtils.spectralProjection(image, "Lightness", "Hue");

                String json = Util.arrayToJson(image.getRgb());
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, json.getBytes().length);

                OutputStream os = exchange.getResponseBody();
                os.write(json.getBytes());
                os.close();

            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
            }
        }
    }

    static class GAStartHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if (!"POST".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }

                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

                String heightStr = extractJsonValue(body, "height");
                String widthStr = extractJsonValue(body, "width");
                String popSizeStr = extractJsonValue(body, "populationSize");
                String eliteStr = extractJsonValue(body, "elite");
                String regenStr = extractJsonValue(body, "regeneration");

                int height = (heightStr != null) ? Integer.parseInt(heightStr) : 100;
                int width = (widthStr != null) ? Integer.parseInt(widthStr) : 133;
                int populationSize = (popSizeStr != null) ? Integer.parseInt(popSizeStr) : 1000;
                int elite = (eliteStr != null) ? Integer.parseInt(eliteStr) : 30;
                int regeneration = (regenStr != null) ? Integer.parseInt(regenStr) : 50;

                String generationFunctionOption = extractJsonValue(body, "generationFunction");
                if (generationFunctionOption == null) {
                    throw new IllegalArgumentException("generationFunction is required");
                }
                String fitnessFunctionOption = extractJsonValue(body, "fitnessFunction");
                if (fitnessFunctionOption == null) {
                    throw new IllegalArgumentException("fitnessFunction is required");
                }
                String fitnessFunctionImagePath = extractJsonValue(body, "fitnessFunctionImagePath");
                if (fitnessFunctionImagePath == null) {
                    throw new IllegalArgumentException("fitnessFunctionImagePath is required");
                }
                String selectionFunctionOption = extractJsonValue(body, "selectionFunction");
                if (selectionFunctionOption == null) {
                    throw new IllegalArgumentException("selectionFunction is required");
                }
                String crossoverFunctionOption = extractJsonValue(body, "crossoverFunction");
                if (crossoverFunctionOption == null) {
                    throw new IllegalArgumentException("crossoverFunction is required");
                }
                String mutationFunctionOption = extractJsonValue(body, "mutationFunction");
                if (mutationFunctionOption == null) {
                    throw new IllegalArgumentException("mutationFunction is required");
                }

                GenerationFunction genFunc = GAFactory.createGenerationFunction(generationFunctionOption);
                FitnessFunction fitFunc = GAFactory.createFitnessFunction(fitnessFunctionOption, fitnessFunctionImagePath, height, width);
                SelectionFunction selFunc = GAFactory.createSelectionFunction(selectionFunctionOption);
                CrossoverFunction crossFunc = GAFactory.createCrossoverFunction(crossoverFunctionOption, fitFunc);
                MutationFunction mutFunc = GAFactory.createMutationFunction(mutationFunctionOption, fitFunc);


                GABuilder builder = new GABuilder();
                builder.setImageHeight(height);
                builder.setImageWidth(width);
                builder.setPopulationSize(populationSize);
                builder.setElite(elite);
                builder.setRegeneration(regeneration);

                builder.setGenerationFunction(genFunc);
                builder.setFitnessFunction(fitFunc);
                builder.setSelectionFunction(selFunc);
                builder.setCrossoverFunction(crossFunc);
                builder.setMutationFunction(mutFunc);
                builder.setFitnessAdjustment(new NormalisationAdjustment());

                GeneticAlgorithm ga = builder.build();
                String sessionID = UUID.randomUUID().toString();
                activeGASessions.put(sessionID, ga);

                String response = "{\"sessionID\": \"" + sessionID + "\"}";
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
            }
        }
    }

    static class GANextHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if (!"POST".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }

                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                String sessionID = extractJsonValue(body, "sessionID");
                if (sessionID == null ) {
                    exchange.sendResponseHeaders(400, -1);
                    return;
                }

                GeneticAlgorithm ga = activeGASessions.get(sessionID);
                if (ga == null) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }
                ga.gaStep();
                BitMapImage bestImage = ga.history.getLatest().getImage();

                String json = Util.arrayToJson(bestImage.getRgb());
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, json.getBytes().length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(json.getBytes());
                }

            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
            }
        }
    }

    static class GAStopHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if (!"POST".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }

                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                String sessionID = extractJsonValue(body, "sessionID");
                if (sessionID == null) {
                    exchange.sendResponseHeaders(400, -1);
                    return;
                }

                GeneticAlgorithm removedGA = activeGASessions.remove(sessionID);
                String response;
                if (removedGA != null) {
                    response = "{\"status\": \"stopped\"}";
                } else {
                    response = "{\"status\": \"not found\"}";
                }

                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
            }
        }
    }

    private static String extractJsonValue(String json, String key) {
        String search = "\"" + key + "\"";
        int start = json.indexOf(search);
        if (start == -1) return null;
        int colon = json.indexOf(':', start);
        if (colon == -1) return null;

        int valueStart = colon + 1;
        while (valueStart < json.length() && (json.charAt(valueStart) == ' ' || json.charAt(valueStart) == '\t')) {
            valueStart++;
        }

        if (valueStart >= json.length()) return null;

        if (json.charAt(valueStart) == '"') {
            int firstQuote = valueStart;
            int secondQuote = json.indexOf('"', firstQuote + 1);
            if (secondQuote == -1) return null;
            return json.substring(firstQuote + 1, secondQuote);
        } else {
            int valueEnd = valueStart;
            while (valueEnd < json.length() && json.charAt(valueEnd) != ',' && json.charAt(valueEnd) != '}' && json.charAt(valueEnd) != '\n') {
                valueEnd++;
            }
            return json.substring(valueStart, valueEnd).trim();
        }
    }
}
