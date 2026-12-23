package com.krewtrip.itinerary.repository;

import com.krewtrip.itinerary.entity.Itinerary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ItineraryRepository extends JpaRepository<Itinerary, Long> {
    List<Itinerary> findByTripOrderByItineraryDateAsc(Long tripId);
    List<Itinerary> findByTripIdAndItineraryDate(Long tripId, LocalDate itineraryDate);
    boolean existsByTripIdAndItineraryDate(Long tripId, LocalDate itineraryDate);
}
