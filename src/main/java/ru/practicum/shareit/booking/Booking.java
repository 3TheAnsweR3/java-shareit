package ru.practicum.shareit.booking;

import lombok.Getter;
import lombok.NonNull;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

/**
 * TODO Sprint add-bookings.
 */
@Getter
public class Booking {
    private Long id;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final Item item;
    private final User booker;
    private BookingStatus status = BookingStatus.WAITING;

    public Booking(@NonNull LocalDateTime start, @NonNull LocalDateTime end, @NonNull Item item, @NonNull User booker) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Начало бронирования должно быть раньше окончания");
        }
        this.start = start;
        this.end = end;
        this.item = item;
        this.booker = booker;
    }

    public void setId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("У бронирования уже есть ID");
        }
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        this.id = id;
    }
}
