package com.websitemonitor.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public class Website {
    private final String url;
    private LocalDateTime lastChecked;
    private String cachedHtml;

    public Website(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }

    public LocalDateTime getLastChecked() {
        return lastChecked;
    }

    public boolean hasCachedVersion() {
        return cachedHtml != null;
    }

    protected void markCheckedNow() {
        lastChecked = LocalDateTime.now();
    }

    protected String downloadContent() {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder content = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    content.append(line).append('\n');
                }
                return content.toString();
            }
        } catch (IOException ex) {
            throw new RuntimeException("Failed to download " + url + ": " + ex.getMessage(), ex);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public boolean check() {
        markCheckedNow();
        String currentHtml = downloadContent();
        if (cachedHtml == null) {
            cachedHtml = currentHtml;
            return false;
        }

        boolean changed = !cachedHtml.equals(currentHtml);
        if (changed) {
            cachedHtml = currentHtml;
        }
        return changed;
    }
}