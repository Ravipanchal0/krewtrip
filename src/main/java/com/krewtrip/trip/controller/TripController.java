package com.krewtrip.trip.controller;

import com.krewtrip.trip.dto.UpdateMemberRoleRequest;
import com.krewtrip.trip.dto.CreateTripRequest;
import com.krewtrip.trip.dto.TripMemberResponse;
import com.krewtrip.trip.dto.TripResponse;
import com.krewtrip.trip.dto.UpdateTripRequest;
import com.krewtrip.trip.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/trip")
@Validated
public class TripController {

    private final TripService tripService;


    @PostMapping
    public ResponseEntity<TripResponse> createTrip(
            Authentication authentication,
            @Valid @RequestBody CreateTripRequest request){

        TripResponse savedTrip = tripService.createTrip(authentication.getName(),request);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTrip);
    }

    @GetMapping
    public ResponseEntity<List<TripResponse>> getMyAllTrips(Authentication authentication){
        List<TripResponse> trips = tripService.getMyAllTrips(authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body(trips);
    }

    @GetMapping("{id}")
    public ResponseEntity<TripResponse> getTripById(Authentication authentication, @PathVariable Long id){
        TripResponse trip = tripService.getTripById(id,authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body(trip);
    }

    @PatchMapping("{id}")
    public ResponseEntity<TripResponse> updateTrip(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UpdateTripRequest request){
        TripResponse updatedTrip = tripService.updateTrip(id,authentication.getName(),request);
        return ResponseEntity.status(HttpStatus.OK).body(updatedTrip);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteTrip(@PathVariable Long id, Authentication authentication){
        tripService.deleteTrip(id,authentication.getName());
        return ResponseEntity.noContent().build();
    }


    @GetMapping("{id}/members")
    public ResponseEntity<List<TripMemberResponse>> getTripMembers(Authentication authentication, @PathVariable Long id){
        List<TripMemberResponse> members = tripService.getTripMembers(id,authentication.getName());
        return ResponseEntity.status(HttpStatus.OK).body(members);
    }

    @PatchMapping("{tripId}/members/{memberId}")
    public ResponseEntity<TripMemberResponse>  updateTripMemberRole(
            @PathVariable Long tripId,
            Authentication authentication,
            @PathVariable Long memberId,
            @Valid @RequestBody UpdateMemberRoleRequest request){
        TripMemberResponse member = tripService.updateTripMemberRole(
                tripId,
                authentication.getName(),
                memberId,
                request
        );
        return ResponseEntity.status(HttpStatus.OK).body(member);
    }

    @DeleteMapping("{tripId}/members/{memberId}")
    public ResponseEntity<Void> removeTripMember(
            @PathVariable Long tripId,
            @PathVariable Long memberId,
            Authentication authentication
    ){
        tripService.removeMember(tripId,memberId,authentication.getName());
        return ResponseEntity.noContent().build();
    }



}
