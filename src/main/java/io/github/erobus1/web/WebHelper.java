package io.github.erobus1.web;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class WebHelper {
    public static JsonObject getJsonFromUrl(String url) {
        HttpURLConnection conn = null;
        try {
            URL u = new URL(url);
            conn = (HttpURLConnection) u.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("User-Agent", "WebHelper/1.0");

            int status = conn.getResponseCode();

            try (InputStreamReader isr = new InputStreamReader(
                    status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream(),
                    StandardCharsets.UTF_8);
                 BufferedReader br = new BufferedReader(isr)) {

                JsonObject json = JsonParser.parseReader(br).getAsJsonObject();

                if (status >= 200 && status < 300) {
                    return json;
                } else {
                    throw new RuntimeException("HTTP " + status + ": " + json);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Fehler beim Abrufen der URL: " + url, e);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }
}
