package com.krewtrip.trip.mapper;

import com.krewtrip.trip.dto.CreateTripRequest;
import com.krewtrip.trip.dto.TripResponse;
import com.krewtrip.trip.entity.Trip;
import com.krewtrip.user.entity.User;

public class TripMapper {

    public TripResponse toDto(Trip trip){
       return new TripResponse(
                trip.getId(),
                trip.getTitle(),
                trip.getDescription(),
                trip.getDestination(),
                trip.getStartDate(),
                trip.getEndDate(),
               trip.getOwner().getId(),
               trip.getOwner().getFullName()
        );
    }

    public Trip toEntity(CreateTripRequest request){
        Trip trip = new Trip();
        trip.setTitle(request.title());
        trip.setDescription(request.description());
        trip.setDestination(request.destination());
        trip.setStartDate(request.startDate());
        trip.setEndDate(request.endDate());

        return trip;
    }
}
