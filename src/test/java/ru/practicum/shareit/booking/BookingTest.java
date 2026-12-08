package ru.practicum.shareit.booking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class BookingTest {
    /*User owner = null;*/
    User owner = new User("Иван", "ivan55@ya.ru");
    /*User booker = null;*/
    User booker = new User("Александр", "alex44@ya.ru");
    /* Item item = null*/
    Item item = new Item("Дрель", "Дрель электрическая 800 Вт", true, owner);

    @Test
    @DisplayName("Хранит переданные даты и начинает со статуса WAITING")
    void shouldInitializeDatesAndWaitingStatus() {
        LocalDateTime start = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(
                2026, 12, 3, 12, 0, 0, 0);
        Booking booking = new Booking(
                start,
                end,
                item,
                booker);

        assertEquals(BookingStatus.WAITING, booking.getStatus());
        assertEquals(start, booking.getStart());
        assertEquals(end, booking.getEnd());
    }

    @Test
    @DisplayName("Отклоняет создание, если время начала совпадает со временем окончания")
    void shouldRejectBookingWhenStartEqualsEnd() {
        LocalDateTime start = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Booking(
                start,
                end,
                item,
                booker));
    }

    @Test
    @DisplayName("Хранит переданные вещь и арендатора")
    void shouldKeepAssignedItemAndBooker() {
        LocalDateTime start = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(
                2026, 12, 3, 12, 0, 0, 0);
        Booking booking = new Booking(
                start,
                end,
                item,
                booker);

        assertSame(booker, booking.getBooker());
        assertSame(item, booking.getItem());
    }

    @Test
    @DisplayName("Отклоняет создание, если время начала позже времени окончания")
    void shouldRejectBookingWhenStartIsAfterEnd() {
        LocalDateTime start = LocalDateTime.of(
                2026, 12, 3, 12, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Booking(
                start,
                end,
                item,
                booker));
    }

    @Test
    @DisplayName("Отклоняет создание бронирования без арендатора")
    void shouldRejectBookingWhenBookerIsNull() {
        LocalDateTime start = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        LocalDateTime end = LocalDateTime.of(
                2026, 12, 3, 12, 0, 0, 0);
        assertThrows(NullPointerException.class, () -> new Booking(
                start,
                end,
                item,
                null));
    }
}
