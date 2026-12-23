package com.krewtrip.trip.entity;

import com.krewtrip.common.entity.Auditable;
import com.krewtrip.enums.TripMemberRole;
import com.krewtrip.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "trip_members", uniqueConstraints = {
        @UniqueConstraint(name = "uk_trip_members_trip_user", columnNames = {"trip_id","user_id"})
})
public class TripMember extends Auditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TripMemberRole role=TripMemberRole.VIEWER;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;


    @Column(name = "joined_at")
    private LocalDateTime joinedAt;
}
