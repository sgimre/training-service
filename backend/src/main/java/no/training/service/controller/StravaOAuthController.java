package no.training.service.controller;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class StravaOAuthController {

    @Value("${strava.client.id}")
    private String clientId;

    @Value("${strava.client.secret}")
    private String clientSecret;

    @Value("${strava.token.url}")
    private String tokenUrl;

    private final WebClient webClient;

    public StravaOAuthController(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    @PostMapping("/exchange-token")
    public ResponseEntity<Map<String, Object>> exchangeToken(@RequestBody Map<String, String> request) {
        String code = request.get("code");

        if (code == null || code.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        JsonNode response = webClient.post()
                .uri(tokenUrl +
                        "?client_id=" + clientId +
                        "&client_secret=" + clientSecret +
                        "&code=" + code +
                        "&grant_type=authorization_code")
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response != null) {
            Map<String, Object> tokenData = Map.of(
                    "access_token", response.get("access_token").asText(),
                    "refresh_token", response.get("refresh_token").asText(),
                    "expires_at", response.get("expires_at").asLong()
            );
            return ResponseEntity.ok(tokenData);
        }

        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/config")
    public ResponseEntity<Map<String, String>> getAuthConfig() {
        return ResponseEntity.ok(Map.of("clientId", clientId));
    }
}
