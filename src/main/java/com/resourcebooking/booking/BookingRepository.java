package com.resourcebooking.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    boolean existsByResource_IdAndStartTimeLessThanAndEndTimeGreaterThan(
            Long resourceId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
    java.util.List<Booking> findByResource_Organization_Id(Long organizationId);

java.util.Optional<Booking> findByIdAndResource_Organization_Id(Long id, Long organizationId);
}