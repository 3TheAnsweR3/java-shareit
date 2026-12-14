package ru.practicum.shareit.item;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

import static org.junit.jupiter.api.Assertions.assertSame;

public class ItemTest {
    @Test
    @DisplayName("Должен возвращать переданного владельца")
    void shouldReturnAssignedOwner() {
        User owner = new User("Иван", "ivan55@ya.ru");
        Item item = new Item("Дрель",
                "Дрель электрическая 800 ватт",
                true, owner);

        assertSame(owner, item.getOwner());
    }
}
