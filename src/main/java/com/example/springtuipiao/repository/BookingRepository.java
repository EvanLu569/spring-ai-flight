package com.example.springtuipiao.repository;

import com.example.springtuipiao.entity.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

    Optional<BookingEntity> findByBookingNumber(String bookingNumber);

    List<BookingEntity> findByPassengerName(String passengerName);

    List<BookingEntity> findByDepartureDate(LocalDate departureDate);

    List<BookingEntity> findByDepartureCityAndArrivalCity(String departureCity, String arrivalCity);

    @Query("SELECT b FROM BookingEntity b WHERE b.passengerName LIKE %:name%")
    List<BookingEntity> findByPassengerNameContaining(@Param("name") String name);

    @Query("SELECT COUNT(b) FROM BookingEntity b WHERE b.departureDate = :date")
    long countByDepartureDate(@Param("date") LocalDate date);

    boolean existsByBookingNumber(String bookingNumber);
}
