package no.training.service.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "activities")
@Data
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long stravaId;

    private String name;

    private String type; // Run, Ride, etc.

    private LocalDateTime startDate;

    private Double distance; // in meters

    private Integer movingTime; // in seconds

    private Integer elapsedTime; // in seconds

    private Double totalElevationGain; // in meters

    private Double averageSpeed; // in m/s

    private Double maxSpeed; // in m/s

    private Integer averageHeartrate;

    private Integer maxHeartrate;

    private String description;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
