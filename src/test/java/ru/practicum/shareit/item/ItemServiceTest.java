package ru.practicum.shareit.item;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.storage.ItemStorage;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.storage.UserStorage;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemServiceTest {
    @Test
    @DisplayName("Возвращает пустой список, если текст поиска равен null")
    void shouldReturnEmptyListWhenSearchTextIsNull() {
        UserService userService = new UserService(new UserStorage());
        ItemService itemService = new ItemServiceImpl(new ItemStorage(), userService);

        assertTrue(itemService.searchItems(null).isEmpty());
    }
}
