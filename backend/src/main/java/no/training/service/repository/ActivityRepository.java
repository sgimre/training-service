package no.training.service.repository;

import no.training.service.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    Optional<Activity> findByStravaId(Long stravaId);

    List<Activity> findByTypeOrderByStartDateDesc(String type);

    List<Activity> findAllByOrderByStartDateDesc();
}
