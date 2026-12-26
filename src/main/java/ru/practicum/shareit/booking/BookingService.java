package ru.practicum.shareit.booking;

import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;

import java.util.List;

public interface BookingService {

    BookingDto createBooking(Long bookerId, BookingRequestDto request);

    BookingDto updateBookingStatus(Long ownerId, Long bookingId, Boolean approved);

    BookingDto getBookingById(Long userId, Long bookingId);

    List<BookingDto> getBookerBookings(Long bookerId, BookingState state);

    List<BookingDto> getOwnerBookings(Long ownerId, BookingState state);
}
