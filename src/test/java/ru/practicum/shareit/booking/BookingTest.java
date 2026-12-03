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
    @DisplayName("Должен возвращать корректные данные при создании бронирования")
    void shouldReturnCurrentDataOfBooking() {
        LocalDateTime currentStartDate = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        LocalDateTime currentEndDate = LocalDateTime.of(
                2026, 12, 3, 12, 0, 0, 0);
        Booking booking = new Booking(
                currentStartDate,
                currentEndDate,
                item,
                booker);

        assertEquals(BookingStatus.WAITING, booking.getStatus());
        assertEquals(currentStartDate, booking.getStart());
        assertEquals(currentEndDate, booking.getEnd());
    }

    @Test
    @DisplayName("Должен выбрасывать исключение когда дата начала бронирования позже или равна концу бронирования")
    void shouldRejectNewBookingWithIncorrectDate() {
        LocalDateTime currentStartDate = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        LocalDateTime currentEndDate = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Booking(
                currentStartDate,
                currentEndDate,
                item,
                booker));
    }

    @Test
    @DisplayName("Должен хранить вещь и арендатора")
    void shouldSaveItemAndBooker() {
        LocalDateTime currentStartDate = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        LocalDateTime currentEndDate = LocalDateTime.of(
                2026, 12, 3, 12, 0, 0, 0);
        Booking booking = new Booking(
                currentStartDate,
                currentEndDate,
                item,
                booker);

        assertNotNull(booking.getBooker());
        assertSame(booker, booking.getBooker());
        assertSame(item, booking.getItem());
    }

    @Test
    @DisplayName("Не должен сохранять бронирование если дата начала позже даты конца бронирования")
    void shouldRejectAddNewBookingWithStartDateAfterEndsDate() {
        LocalDateTime currentStartDate = LocalDateTime.of(
                2026, 12, 3, 12, 0, 0, 0);
        LocalDateTime currentEndDate = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Booking(
                currentStartDate,
                currentEndDate,
                item,
                booker));
    }

    @Test
    @DisplayName("Должен выбрасывать исключение если booker - null")
    void shouldRejectNewBookingWithBookerEqualsNull() {
        LocalDateTime currentStartDate = LocalDateTime.of(
                2026, 12, 3, 10, 0, 0, 0);
        LocalDateTime currentEndDate = LocalDateTime.of(
                2026, 12, 3, 12, 0, 0, 0);
        assertThrows(NullPointerException.class, () -> new Booking(
                currentStartDate,
                currentEndDate,
                item,
                null));
    }
}
