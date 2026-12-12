package ru.practicum.shareit.item.storage;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.item.model.Item;

import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class ItemStorage {
    private final Map<Long, Item> items = new LinkedHashMap<>();
    private long nextId = 1L;

    public Item saveItem(Item item) {
        item.setId(nextId++);
        items.put(item.getId(), item);
        return item;
    }

    public Item findById(Long id) {
        return items.get(id);
    }
}
