package ru.practicum.shareit.request;

import lombok.Getter;
import lombok.NonNull;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

/**
 * TODO Sprint add-item-requests.
 */
@Getter
public class ItemRequest {
    private Long id;
    private final String description;
    private final User requestor;
    private final LocalDateTime created = LocalDateTime.now();

    public ItemRequest(@NonNull String description, @NonNull User requestor) {
        this.description = description;
        this.requestor = requestor;
    }

    public void setId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("У запроса уже есть ID");
        }
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        this.id = id;
    }
}
