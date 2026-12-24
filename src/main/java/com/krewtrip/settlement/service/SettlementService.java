package com.krewtrip.settlement.service;

import com.krewtrip.settlement.dto.CreateSettlementRequest;
import com.krewtrip.settlement.entity.Settlement;
import com.krewtrip.settlement.repository.SettlementRepository;
import com.krewtrip.trip.entity.Trip;
import com.krewtrip.trip.repository.TripMemberRepository;
import com.krewtrip.trip.repository.TripRepository;
import com.krewtrip.user.entity.User;
import com.krewtrip.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SettlementService {

    private final SettlementRepository settlementRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final UserRepository userRepository;


    @Transactional
    public Settlement createSettlement(
            Long tripId,
            Long payerId,
            CreateSettlementRequest request){

        if(payerId.equals(request.payeeId())){
            throw new IllegalArgumentException("Payer and Payee can not be the same");
        }

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found"));

        if(!tripMemberRepository.existsByTripIdAndUserId(tripId, payerId)){
            throw new IllegalArgumentException("Payer is not a member of this trip");
        }
        if(!tripMemberRepository.existsByTripIdAndUserId(tripId, request.payeeId())){
            throw new IllegalArgumentException("Payee is not a member of this trip");
        }

        User payerUser = userRepository.findById(payerId)
                .orElseThrow(() -> new IllegalArgumentException("Payer user not found"));

        User payeeUser = userRepository.findById(request.payeeId())
                .orElseThrow(() -> new IllegalArgumentException("Payee user not found"));

        Settlement settlement = new Settlement();
        settlement.setTrip(trip);
        settlement.setPayer(payerUser);
        settlement.setPayee(payeeUser);
        settlement.setAmount(request.amount());
        settlement.setNote(request.note());
        settlement.setSettledAt(request.settledAt());

        return settlementRepository.save(settlement);

    }
}
