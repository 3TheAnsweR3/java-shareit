package ru.practicum.shareit.request;

import lombok.Getter;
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
    private LocalDateTime created;

    public ItemRequest(String description) {
        this.description = description;
    }
}
