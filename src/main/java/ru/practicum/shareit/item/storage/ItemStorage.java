package ru.practicum.shareit.item.storage;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.item.model.Item;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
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

    public List<Item> findByOwnerId(Long ownerId) {
        List<Item> result = new ArrayList<>();
        for (Item item : items.values()) {
            if (item.getOwner().getId().equals(ownerId)) {
                result.add(item);
            }
        }
        return result;
    }

    public List<Item> searchAvailable(String text) {
        String query = text.toLowerCase(Locale.ROOT);
        List<Item> result = new ArrayList<>();
        for (Item item : items.values()) {
            if (!item.isAvailable()) {
                continue;
            }
            String name = item.getName().toLowerCase(Locale.ROOT);
            String description = item.getDescription().toLowerCase(Locale.ROOT);
            if (name.contains(query) || description.contains(query)) {
                result.add(item);
            }
        }
        return result;
    }
}
