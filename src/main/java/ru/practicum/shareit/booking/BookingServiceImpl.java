package ru.practicum.shareit.booking;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.booking.dto.BookingDto;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.exception.BookingAccessDeniedException;
import ru.practicum.shareit.exception.BookingNotFoundException;
import ru.practicum.shareit.exception.InvalidDataException;
import ru.practicum.shareit.exception.ItemNotFoundException;
import ru.practicum.shareit.exception.ItemUnavailableException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.ItemRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookingRepository;
    private final ItemRepository itemRepository;
    private final UserService userService;

    public BookingServiceImpl(BookingRepository bookingRepository,
                              ItemRepository itemRepository,
                              UserService userService) {
        this.bookingRepository = bookingRepository;
        this.itemRepository = itemRepository;
        this.userService = userService;
    }

    @Override
    public BookingDto createBooking(Long bookerId, BookingRequestDto request) {
        User booker = userService.findById(bookerId);
        Item item = itemRepository.findById(request.getItemId())
                .orElseThrow(() -> new ItemNotFoundException(request.getItemId()));
        if (item.getOwner().getId().equals(bookerId)) {
            throw new InvalidDataException("Нельзя забронировать свою вещь");
        }
        if (!item.isAvailable()) {
            throw new ItemUnavailableException("Эта вещь недоступна к бронированию");
        }
        if (!request.getStart().isBefore(request.getEnd())) {
            throw new InvalidDataException("Дата окончания должна быть позже начала");
        }
        Booking booking = new Booking(request.getStart(), request.getEnd(), item, booker);
        Booking newBooking = bookingRepository.save(booking);
        return BookingMapper.toDto(newBooking);
    }

    @Override
    public BookingDto updateBookingStatus(Long ownerId, Long bookingId, Boolean approved) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Бронирование не найдено"));
        Long actualOwnerId = booking.getItem().getOwner().getId();
        if (!actualOwnerId.equals(ownerId)) {
            throw new BookingAccessDeniedException("Изменить статус бронирования может только владелец вещи");
        }
        if (!booking.getStatus().equals(BookingStatus.WAITING)) {
            throw new InvalidDataException("Статус бронирования уже изменен");
        }
        if (approved) {
            booking.setStatus(BookingStatus.APPROVED);
        } else {
            booking.setStatus(BookingStatus.REJECTED);
        }
        return BookingMapper.toDto(bookingRepository.save(booking));
    }

    @Override
    public BookingDto getBookingById(Long userId, Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Бронирование не найдено"));
        Long ownerId = booking.getItem().getOwner().getId();
        Long bookerId = booking.getBooker().getId();
        if (!ownerId.equals(userId) && !bookerId.equals(userId)) {
            throw new BookingNotFoundException("Бронирование не найдено");
        }
        return BookingMapper.toDto(booking);
    }

    @Override
    public List<BookingDto> getBookerBookings(Long bookerId, BookingState state) {
        userService.checkUserExists(bookerId);
        LocalDateTime now = LocalDateTime.now();
        List<Booking> bookings = switch (state) {
            case ALL -> bookingRepository.findAllByBooker_IdOrderByStartDesc(bookerId);
            case CURRENT -> bookingRepository.findAllByBooker_IdAndStartLessThanEqualAndEndGreaterThanEqualOrderByStartDesc(
                    bookerId, now, now);
            case PAST -> bookingRepository.findAllByBooker_IdAndEndBeforeOrderByStartDesc(bookerId, now);
            case FUTURE -> bookingRepository.findAllByBooker_IdAndStartAfterOrderByStartDesc(bookerId, now);
            case WAITING -> bookingRepository.findAllByBooker_IdAndStatusOrderByStartDesc(bookerId, BookingStatus.WAITING);
            case REJECTED -> bookingRepository.findAllByBooker_IdAndStatusOrderByStartDesc(bookerId, BookingStatus.REJECTED);
        };
        return toDtoList(bookings);
    }

    @Override
    public List<BookingDto> getOwnerBookings(Long ownerId, BookingState state) {
        userService.checkUserExists(ownerId);
        LocalDateTime now = LocalDateTime.now();
        List<Booking> bookings = switch (state) {
            case ALL -> bookingRepository.findAllByItem_Owner_IdOrderByStartDesc(ownerId);
            case CURRENT -> bookingRepository.findAllByItem_Owner_IdAndStartLessThanEqualAndEndGreaterThanEqualOrderByStartDesc(
                    ownerId, now, now);
            case PAST -> bookingRepository.findAllByItem_Owner_IdAndEndBeforeOrderByStartDesc(ownerId, now);
            case FUTURE -> bookingRepository.findAllByItem_Owner_IdAndStartAfterOrderByStartDesc(ownerId, now);
            case WAITING -> bookingRepository.findAllByItem_Owner_IdAndStatusOrderByStartDesc(ownerId, BookingStatus.WAITING);
            case REJECTED -> bookingRepository.findAllByItem_Owner_IdAndStatusOrderByStartDesc(ownerId, BookingStatus.REJECTED);
        };
        return toDtoList(bookings);
    }

    private List<BookingDto> toDtoList(List<Booking> bookings) {
        List<BookingDto> result = new ArrayList<>();
        for (Booking booking : bookings) {
            result.add(BookingMapper.toDto(booking));
        }
        return result;
    }
}
