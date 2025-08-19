package com.stinkytommy;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ImageDownloader {

    static final String DOWNLOAD_PAGE = "Abilities";
    static final String DOWNLOAD_TARGET = "E:/Images/";

    public static void main(String[] args) throws Exception{
        try(HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://runescape.wiki/api.php" +
                            "?action=query" +
                            "&generator=images" +
                            "&prop=imageinfo" +
                            "&iiprop=url" +
                            "&titles=" + DOWNLOAD_PAGE +
                            "&gimlimit=500" +
                            "&format=json"))
                    .build();

            Map<String, String> images = new HashMap<>();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            JsonObject responseJson = new Gson().fromJson(response.body(), JsonObject.class);
            responseJson.getAsJsonObject("query")
                    .getAsJsonObject("pages")
                    .entrySet()
                    .forEach(entry -> {
                        JsonObject image = entry.getValue().getAsJsonObject();
                        images.put(image.getAsJsonPrimitive("title").getAsString(),
                                image.getAsJsonArray("imageinfo").get(0).getAsJsonObject().getAsJsonPrimitive("url").getAsString());
                    });


            for(Map.Entry<String, String> entry : images.entrySet()) {
                String fileName = entry.getKey();

                Pattern pattern = Pattern.compile("^File:(.*)$");
                Matcher matcher = pattern.matcher(fileName);
                if(matcher.find()) {
                    try(InputStream in = URI.create(entry.getValue()).toURL().openStream()) {
                        Files.copy(in, Paths.get(DOWNLOAD_TARGET + matcher.group(1)));
                    }
                }
            }
        }
    }
}
