package ru.practicum.shareit.request;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

/**
 * TODO Sprint add-item-requests.
 */
@Setter
@Getter
public class ItemRequest {
    private Long id;
    private String description;
    private User requestor;
    private LocalDateTime created = LocalDateTime.now();

    public ItemRequest(@NonNull String description, @NonNull User requestor) {
        this.description = description;
        this.requestor = requestor;
    }

    public void setId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("У запроса у же есть ID");
        }
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        this.id = id;
    }
}
