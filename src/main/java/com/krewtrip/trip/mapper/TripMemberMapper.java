package com.krewtrip.trip.mapper;

import com.krewtrip.trip.dto.TripMemberResponse;
import com.krewtrip.trip.entity.TripMember;

public class TripMemberMapper {
    public TripMemberResponse toDto(TripMember tripMember) {
        return new TripMemberResponse(
                tripMember.getId(),
                tripMember.getUser().getFullName(),
                tripMember.getUser().getEmail(),
                tripMember.getRole(),
                tripMember.getJoinedAt()
        );
    }
}
