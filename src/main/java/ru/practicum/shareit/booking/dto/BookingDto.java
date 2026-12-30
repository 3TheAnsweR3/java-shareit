package ru.practicum.shareit.booking.dto;

import lombok.Getter;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.dto.UserDto;

import java.time.LocalDateTime;

@Getter
public class BookingDto {
    private final Long id;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final BookingStatus status;
    private final ItemDto item;
    private final UserDto booker;

    public BookingDto(Long id,
                      LocalDateTime start,
                      LocalDateTime end,
                      BookingStatus status,
                      ItemDto item,
                      UserDto booker) {
        this.id = id;
        this.start = start;
        this.end = end;
        this.status = status;
        this.item = item;
        this.booker = booker;
    }
}
