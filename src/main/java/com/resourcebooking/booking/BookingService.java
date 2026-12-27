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

    public Booking create(Long resourceId, LocalDateTime startTime, LocalDateTime endTime) {
        Resource resource = resourceRepository.findById(resourceId)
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

    public java.util.List<BookingResponse> list() {
    return bookingRepository.findAll().stream()
            .map(booking -> new BookingResponse(
                    booking.getId(),
                    booking.getResource().getId(),
                    booking.getStartTime(),
                    booking.getEndTime()
            ))
            .toList();
            }

    public BookingResponse getById(Long id) {
    return bookingRepository.findById(id)
            .map(booking -> new BookingResponse(
                    booking.getId(),
                    booking.getResource().getId(),
                    booking.getStartTime(),
                    booking.getEndTime()
            ))
            .orElse(null);}

    public boolean delete(Long id) {
    if (!bookingRepository.existsById(id)) {
        return false;
    }
    bookingRepository.deleteById(id);
    return true;}
}