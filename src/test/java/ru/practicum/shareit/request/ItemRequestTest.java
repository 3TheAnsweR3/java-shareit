package ru.practicum.shareit.request;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ItemRequestTest {
    @Test
    @DisplayName("Должен возвращать корректное время создания запроса")
    void shouldReturnCorrectCreatedTime() {
        User correctRequestor = new User("Ivan", "ivan55@ya.ru");
        LocalDateTime before = LocalDateTime.now();
        ItemRequest request = new ItemRequest("Строительный пылесос", correctRequestor);
        LocalDateTime target = request.getCreated();
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(target);

        boolean isBetween = !target.isBefore(before) && !target.isAfter(after);
        assertTrue(isBetween);
    }

    @Test
    @DisplayName("Должен возвращать корректного создателя запроса")
    void shouldReturnCorrectRequestor() {
        User correctRequestor = new User("Ivan", "ivan55@ya.ru");
        ItemRequest request = new ItemRequest("Строительный пылесос", correctRequestor);

        assertSame(correctRequestor, request.getRequestor());
    }
}
