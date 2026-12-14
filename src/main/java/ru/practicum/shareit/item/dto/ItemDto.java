package ru.practicum.shareit.item.dto;

import lombok.Getter;

@Getter
public class ItemDto {
    private final Long id;
    private final String name;
    private final String description;
    private final Boolean available;

    public ItemDto(Long id, String name, String description, Boolean available) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.available = available;
    }
}
