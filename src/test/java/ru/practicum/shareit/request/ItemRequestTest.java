package ru.practicum.shareit.request;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ItemRequestTest {
    @Test
    @DisplayName("Фиксирует время создания нового запроса")
    void shouldSetCreatedTimeDuringConstruction() {
        User requestor = new User("Иван", "ivan55@ya.ru");
        LocalDateTime before = LocalDateTime.now();
        ItemRequest request = new ItemRequest("Строительный пылесос", requestor);
        LocalDateTime created = request.getCreated();
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(created);

        boolean isBetween = !created.isBefore(before) && !created.isAfter(after);
        assertTrue(isBetween);
    }

    @Test
    @DisplayName("Хранит переданного автора запроса")
    void shouldKeepAssignedRequestor() {
        User requestor = new User("Иван", "ivan55@ya.ru");
        ItemRequest request = new ItemRequest("Строительный пылесос", requestor);

        assertSame(requestor, request.getRequestor());
    }
}
