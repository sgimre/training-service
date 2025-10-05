package no.training.service.controller;

import no.training.service.model.Activity;
import no.training.service.service.StravaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ActivityController {

    private final StravaService stravaService;

    public ActivityController(StravaService stravaService) {
        this.stravaService = stravaService;
    }

    @PostMapping("/sync")
    public ResponseEntity<List<Activity>> syncActivities(@RequestBody Map<String, String> request) {
        String accessToken = request.get("accessToken");
        if (accessToken == null || accessToken.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<Activity> activities = stravaService.fetchAndSaveActivities(accessToken);
        return ResponseEntity.ok(activities);
    }

    @GetMapping
    public ResponseEntity<List<Activity>> getAllActivities() {
        return ResponseEntity.ok(stravaService.getAllActivities());
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Activity>> getActivitiesByType(@PathVariable String type) {
        return ResponseEntity.ok(stravaService.getActivitiesByType(type));
    }
}
