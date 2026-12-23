package com.krewtrip.itinerary.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "activities")
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "itinerary_id",nullable = false)
    private Itinerary itinerary;

    @Column(nullable = false,length = 200)
    private String title;

    private String description;

    @Column(length = 200)
    private String location;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "estimated_cost", precision=10,scale=2)
    private BigDecimal estimatedCost;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder=0;
}
