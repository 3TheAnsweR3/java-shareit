package ru.practicum.shareit.item.dto;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class ItemDetailsDto extends ItemDto {
    private final LocalDateTime lastBooking;
    private final LocalDateTime nextBooking;
    private final List<CommentDto> comments;

    public ItemDetailsDto(ItemDto item, LocalDateTime lastBooking, LocalDateTime nextBooking,
                          List<CommentDto> comments) {
        super(item.getId(), item.getName(), item.getDescription(), item.getAvailable());
        this.lastBooking = lastBooking;
        this.nextBooking = nextBooking;
        this.comments = List.copyOf(comments);
    }
}
