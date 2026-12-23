package com.krewtrip.invitation.entity;

import com.krewtrip.enums.InvitationStatus;
import com.krewtrip.enums.TripMemberRole;
import com.krewtrip.trip.entity.Trip;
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
@Table(name = "trip_invitations")
public class TripInvitation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id",nullable = false)
    private Trip trip;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inviter_id",nullable = false)
    private User invitedBy;

    @Column(name = "invitee_email", nullable = false)
    private String inviteeEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TripMemberRole role=TripMemberRole.VIEWER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvitationStatus status=InvitationStatus.PENDING;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
}
