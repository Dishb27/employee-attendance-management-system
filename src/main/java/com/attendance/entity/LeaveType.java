package com.attendance.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "leave_types")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;  // Annual, Casual, Sick, Emergency

    @Column(name = "max_days", nullable = false)
    private Integer maxDays;

    @Column(name = "carryover_days")
    @Builder.Default
    private Integer carryoverDays = 0;

    @Column(name = "is_paid")
    @Builder.Default
    private Boolean isPaid = true;

    private String description;
}
