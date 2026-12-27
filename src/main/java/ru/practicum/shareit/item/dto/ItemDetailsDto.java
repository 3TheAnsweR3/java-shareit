package ru.practicum.shareit.item.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ItemDetailsDto extends ItemDto {
    private final LocalDateTime lastBooking;
    private final LocalDateTime nextBooking;

    public ItemDetailsDto(ItemDto item, LocalDateTime lastBooking, LocalDateTime nextBooking) {
        super(item.getId(), item.getName(), item.getDescription(), item.getAvailable());
        this.lastBooking = lastBooking;
        this.nextBooking = nextBooking;
    }
}
