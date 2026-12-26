package ru.practicum.shareit.item;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.InvalidDataException;
import ru.practicum.shareit.exception.ItemNotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.ItemRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.util.ArrayList;
import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserService userService;

    public ItemServiceImpl(ItemRepository itemRepository, UserService userService) {
        this.itemRepository = itemRepository;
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
        Item savedItem = itemRepository.save(item);
        return ItemMapper.toDto(savedItem);
    }

    @Override
    public ItemDto getItem(Long itemId) {
        return ItemMapper.toDto(findItem(itemId));
    }

    @Override
    public ItemDto updateItem(Long ownerId, Long itemId, ItemDto itemDto) {
        userService.checkUserExists(ownerId);
        Item item = findItem(itemId);
        if (!item.getOwner().getId().equals(ownerId)) {
            throw new ItemNotFoundException(itemId);
        }

        String name = itemDto.getName();
        String description = itemDto.getDescription();
        if (name != null && name.isBlank()) {
            throw new InvalidDataException("Название вещи не может быть пустым");
        }
        if (description != null && description.isBlank()) {
            throw new InvalidDataException("Описание вещи не может быть пустым");
        }

        if (name != null) {
            item.setName(name);
        }
        if (description != null) {
            item.setDescription(description);
        }
        if (itemDto.getAvailable() != null) {
            item.setAvailable(itemDto.getAvailable());
        }
        return ItemMapper.toDto(itemRepository.save(item));
    }

    @Override
    public List<ItemDto> getOwnerItems(Long ownerId) {
        userService.checkUserExists(ownerId);
        return toDtoList(itemRepository.findAllByOwner_Id(ownerId));
    }

    @Override
    public List<ItemDto> searchItems(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return toDtoList(itemRepository.searchAvailable(text));
    }

    private Item findItem(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ItemNotFoundException(itemId));
    }

    private List<ItemDto> toDtoList(List<Item> items) {
        List<ItemDto> result = new ArrayList<>();
        for (Item item : items) {
            result.add(ItemMapper.toDto(item));
        }
        return result;
    }
}
