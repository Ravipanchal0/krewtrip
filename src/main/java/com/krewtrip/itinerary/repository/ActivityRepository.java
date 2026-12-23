package com.krewtrip.itinerary.repository;

import com.krewtrip.itinerary.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
    List<Activity> findByItineraryIdOrderByItineraryItineraryDateAsc(Long itineraryId);
    List<Activity> findByItineraryTripIdOrderByItineraryItineraryDateAsc(Long itineraryTripId);
}
