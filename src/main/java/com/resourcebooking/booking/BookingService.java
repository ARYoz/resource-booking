package com.resourcebooking.booking;

import com.resourcebooking.resource.Resource;
import com.resourcebooking.resource.ResourceRepository;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ResourceRepository resourceRepository;

    public BookingService(BookingRepository bookingRepository, ResourceRepository resourceRepository) {
        this.bookingRepository = bookingRepository;
        this.resourceRepository = resourceRepository;
    }

    public Booking create(Long resourceId, Long organizationId, LocalDateTime startTime, LocalDateTime endTime) {
        Resource resource = resourceRepository.findByIdAndOrganization_Id(resourceId, organizationId)
                .orElseThrow(() -> new IllegalArgumentException("Resource not found"));

        Booking booking = new Booking(resource, startTime, endTime);
        booking.validate();

        boolean occupied = bookingRepository
                .existsByResource_IdAndStartTimeLessThanAndEndTimeGreaterThan(
                        resourceId, endTime, startTime);

        if (occupied) {
            throw new IllegalStateException("Resource is already booked for this time");
        }

        return bookingRepository.save(booking);
    }

    public java.util.List<BookingResponse> list(Long organizationId) {
    return bookingRepository.findByResource_Organization_Id(organizationId).stream()
            .map(booking -> new BookingResponse(
                    booking.getId(),
                    booking.getResource().getId(),
                    booking.getStartTime(),
                    booking.getEndTime()
            ))
            .toList();
            }

    public BookingResponse getById(Long id, Long organizationId) {
    return bookingRepository.findByIdAndResource_Organization_Id(id, organizationId)
            .map(booking -> new BookingResponse(
                    booking.getId(),
                    booking.getResource().getId(),
                    booking.getStartTime(),
                    booking.getEndTime()
            ))
            .orElse(null);}

    public boolean delete(Long id, Long organizationId) {
    return bookingRepository.findByIdAndResource_Organization_Id(id, organizationId)
            .map(booking -> {
                bookingRepository.delete(booking);
                return true;
            })
            .orElse(false);}
}