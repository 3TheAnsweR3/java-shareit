package ru.practicum.shareit.item;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingRepository.BookingDates;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.exception.InvalidDataException;
import ru.practicum.shareit.exception.ItemNotFoundException;
import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.dto.ItemDetailsDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.CommentRepository;
import ru.practicum.shareit.item.storage.ItemRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserService userService;
    private final BookingRepository bookingRepository;
    private final CommentRepository commentRepository;

    public ItemServiceImpl(ItemRepository itemRepository, UserService userService,
                           BookingRepository bookingRepository, CommentRepository commentRepository) {
        this.itemRepository = itemRepository;
        this.userService = userService;
        this.bookingRepository = bookingRepository;
        this.commentRepository = commentRepository;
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
    @Transactional
    public CommentDto createComment(Long authorId, Long itemId, CommentDto commentDto) {
        User author = userService.findById(authorId);
        Item item = findItem(itemId);
        boolean hasCompletedBooking = bookingRepository.existsByItem_IdAndBooker_IdAndStatusAndEndBefore(
                itemId, authorId, BookingStatus.APPROVED, LocalDateTime.now());
        if (!hasCompletedBooking) {
            throw new InvalidDataException("Оставить отзыв можно только после окончания аренды этой вещи");
        }

        Comment comment = new Comment(commentDto.getText(), item, author);
        Comment savedComment = commentRepository.save(comment);
        return ItemMapper.toCommentDto(savedComment);
    }

    @Override
    @Transactional(readOnly = true)
    public ItemDetailsDto getItem(Long itemId) {
        Item item = findItem(itemId);
        List<CommentDto> comments = getCommentsByItem(List.of(item)).getOrDefault(itemId, List.of());
        return new ItemDetailsDto(ItemMapper.toDto(item), null, null, comments);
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
    @Transactional(readOnly = true)
    public List<ItemDetailsDto> getOwnerItems(Long ownerId) {
        userService.checkUserExists(ownerId);
        List<Item> items = itemRepository.findAllByOwner_Id(ownerId);
        if (items.isEmpty()) {
            return List.of();
        }

        Map<Long, BookingDates> datesByItem = new HashMap<>();
        for (BookingDates dates : bookingRepository.findBookingDates(ownerId, BookingStatus.APPROVED,
                LocalDateTime.now())) {
            datesByItem.put(dates.getItemId(), dates);
        }

        Map<Long, List<CommentDto>> commentsByItem = getCommentsByItem(items);
        List<ItemDetailsDto> result = new ArrayList<>();
        for (Item item : items) {
            BookingDates dates = datesByItem.get(item.getId());
            LocalDateTime lastBooking = dates == null ? null : dates.getLastBooking();
            LocalDateTime nextBooking = dates == null ? null : dates.getNextBooking();
            List<CommentDto> comments = commentsByItem.getOrDefault(item.getId(), List.of());
            result.add(new ItemDetailsDto(ItemMapper.toDto(item), lastBooking, nextBooking, comments));
        }
        return result;
    }

    @Override
    public List<ItemDto> searchItems(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return toDtoList(itemRepository.searchAvailable(text));
    }

    private Map<Long, List<CommentDto>> getCommentsByItem(List<Item> items) {
        Map<Long, List<CommentDto>> commentsByItem = new HashMap<>();
        for (Comment comment : commentRepository.findAllByItemInOrderByIdAsc(items)) {
            Long itemId = comment.getItem().getId();
            commentsByItem.computeIfAbsent(itemId, id -> new ArrayList<>()).add(ItemMapper.toCommentDto(comment));
        }
        return commentsByItem;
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
