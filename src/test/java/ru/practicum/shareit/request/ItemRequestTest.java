package ru.practicum.shareit.request;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ItemRequestTest {
    @Test
    @DisplayName("Должен возвращать корректное время создания запроса")
    void shouldReturnCorrectCreatedTime() {
        LocalDateTime before = LocalDateTime.now();
        ItemRequest request = new ItemRequest("Строительный пылесос");
        LocalDateTime target = request.getCreated();
        LocalDateTime after = LocalDateTime.now();

        assertNotNull(target);

        boolean isBetween = !target.isBefore(before) && !target.isAfter(after);
        assertTrue(isBetween);
    }
}
