package com.minishop;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpSession;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
public class ImageSearchController {
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public ImageSearchController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @GetMapping("/api/images/search")
    public List<Map<String, String>> search(@RequestParam String query, HttpSession session) {
        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required.");
        }
        if (query.isBlank() || query.length() > 120) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Search query must be 1 to 120 characters.");
        }
        String key = System.getenv("PEXELS_API_KEY");
        if (key == null || key.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Image search is unavailable. Configure PEXELS_API_KEY.");
        }
        try {
            String url = "https://api.pexels.com/v1/search?per_page=12&query="
                    + URLEncoder.encode(query, StandardCharsets.UTF_8);
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("Authorization", key).GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Image provider request failed.");
            }
            JsonNode photos = objectMapper.readTree(response.body()).path("photos");
            List<Map<String, String>> results = new ArrayList<>();
            for (JsonNode photo : photos) {
                String image = photo.path("src").path("medium").asText("");
                if (!image.isBlank()) results.add(Map.of(
                        "url", image,
                        "alt", photo.path("alt").asText(query),
                        "photographer", photo.path("photographer").asText("Pexels")));
            }
            return results;
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Could not search product images.");
        }
    }
}
