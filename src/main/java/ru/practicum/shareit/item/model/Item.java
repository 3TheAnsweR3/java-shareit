package ru.practicum.shareit.item.model;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.user.User;

/**
 * TODO Sprint add-controllers.
 */
@Getter
@Setter
public class Item {
    private Long id;
    private String name;
    private String description;
    private boolean available;
    private User owner;
    private ItemRequest request;

    public Item(@NonNull String name,
                @NonNull String description,
                boolean available,
                @NonNull User owner) {
        this.name = name;
        this.description = description;
        this.available = available;
        this.owner = owner;
    }

    public void setId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("У вещи у же есть ID");
        }
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        this.id = id;
    }
}
