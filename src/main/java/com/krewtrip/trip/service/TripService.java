package com.krewtrip.trip.service;

import com.krewtrip.common.exception.ResourceNotFoundException;
import com.krewtrip.enums.TripMemberRole;
import com.krewtrip.trip.dto.UpdateMemberRoleRequest;
import com.krewtrip.trip.dto.CreateTripRequest;
import com.krewtrip.trip.dto.TripMemberResponse;
import com.krewtrip.trip.dto.TripResponse;
import com.krewtrip.trip.dto.UpdateTripRequest;
import com.krewtrip.trip.entity.Trip;
import com.krewtrip.trip.entity.TripMember;
import com.krewtrip.trip.mapper.TripMapper;
import com.krewtrip.trip.mapper.TripMemberMapper;
import com.krewtrip.trip.repository.TripMemberRepository;
import com.krewtrip.trip.repository.TripRepository;
import com.krewtrip.user.entity.User;
import com.krewtrip.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TripService {

    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final TripMemberRepository tripMemberRepository;
    private final TripMapper tripMapper;
    private final TripMemberMapper tripMemberMapper;


    public TripResponse createTrip(String authenticatedEmail, CreateTripRequest request){

        validateDates(request.startDate(),request.endDate());

        User owner = getUserByEmail(authenticatedEmail);

        Trip trip = new Trip();

        trip.setTitle(request.title().trim());
        trip.setDescription(request.description().trim());
        trip.setDestination(request.destination().trim());
        trip.setStartDate(request.startDate());
        trip.setEndDate(request.endDate());
        trip.setOwner(owner);

        Trip savedTrip = tripRepository.save(trip);

        TripMember ownerMembership = new TripMember();

        ownerMembership.setTrip(savedTrip);
        ownerMembership.setUser(owner);
        ownerMembership.setRole(TripMemberRole.OWNER);
        ownerMembership.setJoinedAt(LocalDateTime.now());

        tripMemberRepository.save(ownerMembership);

        return tripMapper.toDto(savedTrip);
    }

    @Transactional(readOnly = true)
    public List<TripResponse> getMyAllTrips(String authenticatedEmail){
        User user  = getUserByEmail(authenticatedEmail);

        List<Trip> trips = tripRepository.findByUserId(user.getId());

        return trips.stream()
                .map(tripMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TripResponse getTripById(Long tripId,String authenticatedEmail){
        User user = getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireMembership(trip.getId(),user.getId());
        return tripMapper.toDto(trip);
    }

    public TripResponse updateTrip(Long tripId, String authenticatedEmail, UpdateTripRequest request){
        validateDates(request.startDate(),request.endDate());

        User user = getUserByEmail(authenticatedEmail);

        Trip trip = getTrip(tripId);

        requireOwnership(trip,user);

        trip.setTitle(request.title().trim());
        trip.setDescription(request.description().trim());
        trip.setDestination(request.destination().trim());
        trip.setStartDate(request.startDate());
        trip.setEndDate(request.endDate());

        Trip updatedTrip = tripRepository.save(trip);
        return tripMapper.toDto(updatedTrip);
    }

    public void deleteTrip(Long tripId, String authenticatedEmail){
        User user = getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireOwnership(trip,user);
        tripMemberRepository.deleteAll(tripMemberRepository.findByTripId(tripId));
        tripRepository.deleteById(trip.getId());
    }

    public List<TripMemberResponse> getTripMembers(Long tripId, String authenticatedEmail){
        User user = getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireMembership(trip.getId(),user.getId());

        List<TripMember> members = tripMemberRepository.findByTripId(trip.getId());

        return members.stream()
                .map(tripMemberMapper::toDto)
                .toList();
    }

    public TripMemberResponse updateTripMemberRole(
            Long tripId,
            String authenticatedEmail,
            Long userId,
            UpdateMemberRoleRequest request
    ){
        User owner = getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireOwnership(trip,owner);

        if(request.role().equals(TripMemberRole.OWNER)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Owner can not be changed through this endpoint");
        }

        TripMember user = tripMemberRepository.findByTripIdAndUserId(tripId,userId)
                .orElseThrow(()-> new ResourceNotFoundException("Trip member not found"));

        if(user.getRole().equals(TripMemberRole.OWNER)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"The owner role can not be changed");
        }

        user.setRole(request.role());
        TripMember updatedUser = tripMemberRepository.save(user);
        return tripMemberMapper.toDto(updatedUser);
    }

    public void removeMember(Long tripId, Long userId, String authenticatedEmail){
        User owner = getUserByEmail(authenticatedEmail);
        Trip trip = getTrip(tripId);
        requireOwnership(trip,owner);

        TripMember user = tripMemberRepository.findByTripIdAndUserId(tripId,userId)
                .orElseThrow(()-> new ResourceNotFoundException("Trip member not found"));

        if(user.getRole().equals(TripMemberRole.OWNER)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Trip owner can not be removed");
        }
        tripMemberRepository.delete(user);
    }



    private Trip getTrip(Long id){
        return tripRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Trip not found"));
    }
    private User getUserByEmail(String email){
        return userRepository.findByEmail(email)
                .orElseThrow(()-> new ResourceNotFoundException("User not found"));
    }
    private void requireOwnership(Trip trip,User user){
        boolean isOwner = trip.getOwner().getId().equals(user.getId());
        if(!isOwner){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Only trip owner can perform this action");
        }
    }
    private void requireMembership(Long tripId,Long userId){
        if(!tripMemberRepository.existsByTripIdAndUserId(tripId,userId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You're not a member of this trip");
        }
    }
    private void validateDates(LocalDate startDate, LocalDate endDate){
        if(endDate.isBefore(startDate)){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"End date cannot be before start date");
        }
    }
}
