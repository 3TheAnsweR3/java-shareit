package ru.practicum.shareit.booking.dto;

import jakarta.validation.constraints.Future;
import lombok.Data;
import lombok.NonNull;

import java.time.LocalDateTime;

@Data
public class BookingRequestDto {
    @NonNull
    private final Long itemId;
    @Future
    @NonNull
    private final LocalDateTime start;
    @Future
    @NonNull
    private final LocalDateTime end;
}
