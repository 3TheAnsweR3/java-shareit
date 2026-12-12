package ru.practicum.shareit.item;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.InvalidDataException;
import ru.practicum.shareit.exception.ItemNotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.ItemStorage;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

@Service
public class ItemServiceImpl implements ItemService {
    private final ItemStorage itemStorage;
    private final UserService userService;

    public ItemServiceImpl(ItemStorage itemStorage, UserService userService) {
        this.itemStorage = itemStorage;
        this.userService = userService;
    }

    @Override
    public ItemDto createItem(Long ownerId, ItemDto itemDto) {
        User owner = userService.findById(ownerId);
        if (itemDto.getName() == null || itemDto.getName().isBlank()) {
            throw new InvalidDataException("Укажите название вещи");
        }
        if (itemDto.getDescription() == null || itemDto.getDescription().isBlank()) {
            throw new InvalidDataException("Укажите описание вещи");
        }
        if (itemDto.getAvailable() == null) {
            throw new InvalidDataException("Укажите доступность вещи");
        }
        Item item = ItemMapper.toItem(itemDto, owner);
        Item savedItem = itemStorage.saveItem(item);
        return ItemMapper.toDto(savedItem);
    }

    @Override
    public ItemDto getItem(Long itemId) {
        return ItemMapper.toDto(findItem(itemId));
    }

    private Item findItem(Long itemId) {
        Item item = itemStorage.findById(itemId);
        if (item == null) {
            throw new ItemNotFoundException(itemId);
        }
        return item;
    }
}
