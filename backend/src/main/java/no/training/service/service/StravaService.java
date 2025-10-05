package no.training.service.service;

import com.fasterxml.jackson.databind.JsonNode;
import no.training.service.model.Activity;
import no.training.service.repository.ActivityRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class StravaService {

    private final WebClient webClient;
    private final ActivityRepository activityRepository;

    @Value("${strava.api.url}")
    private String stravaApiUrl;

    public StravaService(WebClient.Builder webClientBuilder, ActivityRepository activityRepository) {
        this.webClient = webClientBuilder.build();
        this.activityRepository = activityRepository;
    }

    public List<Activity> fetchAndSaveActivities(String accessToken) {
        JsonNode activities = webClient.get()
                .uri(stravaApiUrl + "/athlete/activities?per_page=30")
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (activities != null && activities.isArray()) {
            for (JsonNode activityNode : activities) {
                Activity activity = parseActivity(activityNode);

                // Only save if not already in database
                if (activityRepository.findByStravaId(activity.getStravaId()).isEmpty()) {
                    activityRepository.save(activity);
                }
            }
        }

        return activityRepository.findAllByOrderByStartDateDesc();
    }

    private Activity parseActivity(JsonNode node) {
        Activity activity = new Activity();
        activity.setStravaId(node.get("id").asLong());
        activity.setName(node.has("name") ? node.get("name").asText() : "");
        activity.setType(node.has("type") ? node.get("type").asText() : "");

        if (node.has("start_date")) {
            activity.setStartDate(LocalDateTime.ofInstant(
                    Instant.parse(node.get("start_date").asText()),
                    ZoneId.systemDefault()));
        }

        activity.setDistance(node.has("distance") ? node.get("distance").asDouble() : 0.0);
        activity.setMovingTime(node.has("moving_time") ? node.get("moving_time").asInt() : 0);
        activity.setElapsedTime(node.has("elapsed_time") ? node.get("elapsed_time").asInt() : 0);
        activity.setTotalElevationGain(node.has("total_elevation_gain") ? node.get("total_elevation_gain").asDouble() : 0.0);
        activity.setAverageSpeed(node.has("average_speed") ? node.get("average_speed").asDouble() : 0.0);
        activity.setMaxSpeed(node.has("max_speed") ? node.get("max_speed").asDouble() : 0.0);

        if (node.has("average_heartrate")) {
            activity.setAverageHeartrate(node.get("average_heartrate").asInt());
        }
        if (node.has("max_heartrate")) {
            activity.setMaxHeartrate(node.get("max_heartrate").asInt());
        }

        return activity;
    }

    public List<Activity> getAllActivities() {
        return activityRepository.findAllByOrderByStartDateDesc();
    }

    public List<Activity> getActivitiesByType(String type) {
        return activityRepository.findByTypeOrderByStartDateDesc(type);
    }
}
