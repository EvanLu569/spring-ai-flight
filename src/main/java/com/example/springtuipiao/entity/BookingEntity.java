package com.example.springtuipiao.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预订实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "booking")
public class BookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "passenger_name", nullable = false, length = 100)
    private String passengerName;

    @Column(name = "departure_date", nullable = false)
    private LocalDate departureDate;

    @Column(name = "departure_city", nullable = false, length = 50)
    private String departureCity;

    @Column(name = "arrival_city", nullable = false, length = 50)
    private String arrivalCity;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "booking_class", nullable = false, length = 20)
    private String bookingClass;

    @Column(name = "booking_number", unique = true, nullable = false, length = 20)
    private String bookingNumber;

    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @Column(name = "updated_time")
    private LocalDateTime updatedTime;

    @PrePersist
    protected void onCreate() {
        this.createdTime = LocalDateTime.now();
        this.updatedTime = LocalDateTime.now();

        // 生成预订号
        if (this.bookingNumber == null) {
            this.bookingNumber = "BK" + System.currentTimeMillis();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedTime = LocalDateTime.now();
    }
}