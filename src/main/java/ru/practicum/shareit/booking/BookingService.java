package ru.practicum.shareit.booking;

import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;

public interface BookingService {

    BookingDto createBooking(Long bookerId, BookingRequestDto request);

    BookingDto updateBookingStatus(Long ownerId, Long bookingId, Boolean approved);

    BookingDto getBookingById(Long userId, Long bookingId);
}
