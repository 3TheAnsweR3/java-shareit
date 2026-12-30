package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.ItemDto;

import java.util.List;

public interface ItemService {
    ItemDto createItem(Long ownerId, ItemDto itemDto);

    CommentDto createComment(Long authorId, Long itemId, CommentDto commentDto);

    ItemDetailsDto getItem(Long itemId);

    ItemDto updateItem(Long ownerId, Long itemId, ItemDto itemDto);

    List<ItemDetailsDto> getOwnerItems(Long ownerId);

    List<ItemDto> searchItems(String text);
}
