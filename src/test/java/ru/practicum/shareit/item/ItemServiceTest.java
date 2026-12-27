package ru.practicum.shareit.item;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.item.storage.CommentRepository;
import ru.practicum.shareit.item.storage.ItemRepository;
import ru.practicum.shareit.user.UserService;
import ru.practicum.shareit.user.UserServiceImpl;
import ru.practicum.shareit.user.storage.UserRepository;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemServiceTest {

    @Test
    @DisplayName("Возвращает пустой список, если текст поиска равен null")
    void shouldReturnEmptyListWhenSearchTextIsNull() {
        UserService userService = new UserServiceImpl(Mockito.mock(UserRepository.class));
        ItemService itemService = new ItemServiceImpl(Mockito.mock(ItemRepository.class), userService,
                Mockito.mock(BookingRepository.class), Mockito.mock(CommentRepository.class));

        assertTrue(itemService.searchItems(null).isEmpty());
    }
}
