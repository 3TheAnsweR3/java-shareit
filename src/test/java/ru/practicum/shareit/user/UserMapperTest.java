package ru.practicum.shareit.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.user.dto.UserDto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class UserMapperTest {
    @Test
    @DisplayName("Переносит ID, имя и email пользователя в DTO")
    void shouldCopyIdNameAndEmailToDto() {
        User user = new User("Иван", "ivan55@ya.ru");
        user.setId(42L);
        UserDto dto = UserMapper.toDto(user);

        assertEquals(user.getId(), dto.getId());
        assertEquals(user.getName(), dto.getName());
        assertEquals(user.getEmail(), dto.getEmail());
    }

    @Test
    @DisplayName("Переносит имя и email, но не назначает ID")
    void shouldCreateUserWithoutIdFromDto() {
        UserDto dto = new UserDto(42L, "Иван", "ivan55@ya.ru");
        User user = UserMapper.toUser(dto);

        assertNull(user.getId());
        assertEquals(dto.getName(), user.getName());
        assertEquals(dto.getEmail(), user.getEmail());
    }

}
