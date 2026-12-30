package ru.practicum.shareit.booking;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.ItemRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.storage.UserRepository;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class BookingApiTest {
    private static final String USER_ID_HEADER = "X-Sharer-User-Id";
    private static final String DRILL =
            "{\"name\":\"Дрель\",\"description\":\"Электрическая\",\"available\":true}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Владелец не может забронировать свою вещь")
    void shouldRejectBookingOwnItem() throws Exception {
        Long ownerId = createUser("Иван", "ivan19@ya.ru");
        Long itemId = createItem(ownerId, DRILL);
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        BookingRequestDto request = new BookingRequestDto(itemId, start, start.plusDays(1));

        mockMvc.perform(post("/bookings")
                        .header(USER_ID_HEADER, ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/bookings").header(USER_ID_HEADER, ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @DisplayName("Владелец подтверждает бронирование")
    void shouldApproveBooking() throws Exception {
        Long ownerId = createUser("Иван", "ivan11@ya.ru");
        Long bookerId = createUser("Алексей", "alex23@ya.ru");
        Long itemId = createItem(ownerId, DRILL);

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        Long bookingId = createBooking(bookerId, itemId, start, start.plusDays(1));

        mockMvc.perform(patch("/bookings/{bookingId}", bookingId)
                        .header(USER_ID_HEADER, ownerId)
                        .param("approved", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    @DisplayName("Владелец отклоняет бронирование")
    void shouldRejectBooking() throws Exception {
        Long ownerId = createUser("Иван", "ivan12@ya.ru");
        Long bookerId = createUser("Алексей", "alex24@ya.ru");
        Long itemId = createItem(ownerId, DRILL);

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        Long bookingId = createBooking(bookerId, itemId, start, start.plusDays(1));

        mockMvc.perform(patch("/bookings/{bookingId}", bookingId)
                        .header(USER_ID_HEADER, ownerId)
                        .param("approved", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId))
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }

    @Test
    @DisplayName("Только владелец вещи может подтвердить или отклонить бронирование")
    void shouldForbidChangingBookingStatusByNonOwner() throws Exception {
        Long ownerId = createUser("Иван", "ivan18@ya.ru");
        Long bookerId = createUser("Ольга", "olga20@ya.ru");
        Long otherId = createUser("Павел", "pavel31@ya.ru");
        Long itemId = createItem(ownerId, DRILL);
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        Long bookingId = createBooking(bookerId, itemId, start, start.plusDays(1));

        mockMvc.perform(patch("/bookings/{bookingId}", bookingId)
                        .header(USER_ID_HEADER, otherId)
                        .param("approved", "true"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/bookings/{bookingId}", bookingId)
                        .header(USER_ID_HEADER, bookerId)
                        .param("approved", "false"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/bookings/{bookingId}", bookingId)
                        .header(USER_ID_HEADER, ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("WAITING"));
    }

    @Test
    @DisplayName("Возвращает 404 при подтверждении несуществующего бронирования")
    void shouldReturnNotFoundWhenApprovingMissingBooking() throws Exception {
        Long ownerId = createUser("Анна", "anna32@ya.ru");

        mockMvc.perform(patch("/bookings/{bookingId}", Long.MAX_VALUE)
                        .header(USER_ID_HEADER, ownerId)
                        .param("approved", "true"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Владелец и арендатор получают бронирование по ID")
    void shouldReturnBookingById() throws Exception {
        Long ownerId = createUser("Иван", "ivan13@ya.ru");
        Long bookerId = createUser("Алексей", "alex25@ya.ru");
        Long itemId = createItem(ownerId, DRILL);

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        Long bookingId = createBooking(bookerId, itemId, start, start.plusDays(1));

        mockMvc.perform(get("/bookings/{bookingId}", bookingId)
                        .header(USER_ID_HEADER, bookerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId))
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.item.id").value(itemId))
                .andExpect(jsonPath("$.booker.id").value(bookerId));

        mockMvc.perform(get("/bookings/{bookingId}", bookingId)
                        .header(USER_ID_HEADER, ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId))
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.item.id").value(itemId))
                .andExpect(jsonPath("$.booker.id").value(bookerId));
    }

    @Test
    @DisplayName("Арендатор получает только свои бронирования от новых к старым")
    void shouldReturnBookerBookings() throws Exception {
        Long ownerId = createUser("Иван", "ivan14@ya.ru");
        Long bookerId = createUser("Алексей", "alex26@ya.ru");
        Long anotherBookerId = createUser("Сергей", "sergey27@ya.ru");
        Long itemId = createItem(ownerId, DRILL);

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        Long firstBookingId = createBooking(bookerId, itemId, start, start.plusDays(1));
        Long secondBookingId = createBooking(bookerId, itemId, start.plusDays(2), start.plusDays(3));
        createBooking(anotherBookerId, itemId, start.plusDays(4), start.plusDays(5));

        mockMvc.perform(get("/bookings")
                        .header(USER_ID_HEADER, bookerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(secondBookingId))
                .andExpect(jsonPath("$[1].id").value(firstBookingId));
    }

    @Test
    @DisplayName("Владелец получает бронирования всех своих вещей от новых к старым")
    void shouldReturnOwnerBookings() throws Exception {
        Long ownerId = createUser("Иван", "ivan15@ya.ru");
        Long anotherOwnerId = createUser("Ольга", "olga16@ya.ru");
        Long bookerId = createUser("Алексей", "alex28@ya.ru");
        Long firstItemId = createItem(ownerId, DRILL);
        Long secondItemId = createItem(ownerId,
                "{\"name\":\"Молоток\",\"description\":\"Стальной\",\"available\":true}");
        Long otherItemId = createItem(anotherOwnerId,
                "{\"name\":\"Пила\",\"description\":\"Ручная\",\"available\":true}");

        LocalDateTime start = LocalDateTime.now().plusDays(1);
        Long firstBookingId = createBooking(bookerId, firstItemId, start, start.plusDays(1));
        Long secondBookingId = createBooking(bookerId, secondItemId, start.plusDays(2), start.plusDays(3));
        createBooking(bookerId, otherItemId, start.plusDays(4), start.plusDays(5));

        mockMvc.perform(get("/bookings/owner")
                        .header(USER_ID_HEADER, ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(secondBookingId))
                .andExpect(jsonPath("$[1].id").value(firstBookingId));
    }

    @Test
    @DisplayName("Фильтрует бронирования арендатора и владельца по state")
    void shouldFilterBookingsByState() throws Exception {
        Long ownerId = createUser("Иван", "ivan17@ya.ru");
        Long bookerId = createUser("Алексей", "alex29@ya.ru");
        Long itemId = createItem(ownerId, DRILL);

        LocalDateTime now = LocalDateTime.now();
        Item item = itemRepository.findById(itemId).orElseThrow();
        User booker = userRepository.findById(bookerId).orElseThrow();

        Long pastId = saveBooking(item, booker, now.minusDays(3), now.minusDays(2), BookingStatus.APPROVED);
        Long currentId = saveBooking(item, booker, now.minusDays(1), now.plusDays(1), BookingStatus.APPROVED);
        Long futureId = saveBooking(item, booker, now.plusDays(2), now.plusDays(3), BookingStatus.APPROVED);
        Long waitingId = saveBooking(item, booker, now.plusDays(4), now.plusDays(5), BookingStatus.WAITING);
        Long rejectedId = saveBooking(item, booker, now.plusDays(6), now.plusDays(7), BookingStatus.REJECTED);

        checkBookingStates("/bookings", bookerId, pastId, currentId, futureId, waitingId, rejectedId);
        checkBookingStates("/bookings/owner", ownerId, pastId, currentId, futureId, waitingId, rejectedId);
    }

    @Test
    @DisplayName("Показывает ближайшие подтверждённые бронирования каждой вещи владельца")
    void shouldShowBookingDatesForOwnerItems() throws Exception {
        Long ownerId = createUser("Иван", "ivan36@ya.ru");
        Long bookerId = createUser("Мария", "maria37@ya.ru");
        Long drillId = createItem(ownerId, DRILL);
        Long hammerId = createItem(ownerId,
                "{\"name\":\"Молоток\",\"description\":\"Стальной\",\"available\":true}");

        Item drill = itemRepository.findById(drillId).orElseThrow();
        Item hammer = itemRepository.findById(hammerId).orElseThrow();
        User booker = userRepository.findById(bookerId).orElseThrow();
        LocalDateTime now = LocalDateTime.now().withSecond(15).withNano(0);
        saveBooking(drill, booker, now.minusDays(7), now.minusDays(6), BookingStatus.APPROVED);
        saveBooking(drill, booker, now.minusDays(4), now.minusDays(3), BookingStatus.APPROVED);
        saveBooking(drill, booker, now.minusDays(2), now.minusDays(1), BookingStatus.REJECTED);
        saveBooking(drill, booker, now.plusDays(1), now.plusDays(2), BookingStatus.WAITING);
        saveBooking(drill, booker, now.plusDays(3), now.plusDays(4), BookingStatus.APPROVED);
        saveBooking(drill, booker, now.plusDays(6), now.plusDays(7), BookingStatus.APPROVED);
        saveBooking(hammer, booker, now.minusDays(1), now.plusDays(1), BookingStatus.APPROVED);

        String drillPath = "$[?(@.id == " + drillId + ")]";
        String hammerPath = "$[?(@.id == " + hammerId + ")]";
        mockMvc.perform(get("/items").header(USER_ID_HEADER, ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath(drillPath + ".lastBooking", contains(now.minusDays(4).toString())))
                .andExpect(jsonPath(drillPath + ".nextBooking", contains(now.plusDays(3).toString())))
                .andExpect(jsonPath(hammerPath + ".lastBooking", contains(now.minusDays(1).toString())))
                .andExpect(jsonPath(hammerPath + ".nextBooking", contains(nullValue())));
    }

    @Test
    @DisplayName("Возвращает пустые даты, если вещь ещё не бронировали")
    void shouldReturnNullDatesForItemWithoutBookings() throws Exception {
        Long ownerId = createUser("Алексей", "alex38@ya.ru");
        createItem(ownerId, DRILL);

        mockMvc.perform(get("/items").header(USER_ID_HEADER, ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lastBooking").value(nullValue()))
                .andExpect(jsonPath("$[0].nextBooking").value(nullValue()));
    }

    @Test
    @DisplayName("Не показывает арендатору даты бронирований в карточке вещи")
    void shouldHideBookingDatesFromBooker() throws Exception {
        Long ownerId = createUser("Ольга", "olga39@ya.ru");
        Long bookerId = createUser("Иван", "ivan40@ya.ru");
        Long itemId = createItem(ownerId, DRILL);
        Item item = itemRepository.findById(itemId).orElseThrow();
        User booker = userRepository.findById(bookerId).orElseThrow();
        LocalDateTime now = LocalDateTime.now();
        saveBooking(item, booker, now.minusDays(2), now.minusDays(1), BookingStatus.APPROVED);
        saveBooking(item, booker, now.plusDays(1), now.plusDays(2), BookingStatus.APPROVED);

        mockMvc.perform(get("/items/{itemId}", itemId).header(USER_ID_HEADER, bookerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastBooking").value(nullValue()))
                .andExpect(jsonPath("$.nextBooking").value(nullValue()));
    }

    private Long saveBooking(Item item, User booker, LocalDateTime start, LocalDateTime end, BookingStatus status) {
        Booking booking = new Booking(start, end, item, booker);
        booking.setStatus(status);
        return bookingRepository.save(booking).getId();
    }

    private void checkBookingStates(String path, Long userId, Long pastId, Long currentId,
                                    Long futureId, Long waitingId, Long rejectedId) throws Exception {
        checkBookingList(path, userId, "ALL", rejectedId, waitingId, futureId, currentId, pastId);
        checkBookingList(path, userId, "CURRENT", currentId);
        checkBookingList(path, userId, "PAST", pastId);
        checkBookingList(path, userId, "FUTURE", rejectedId, waitingId, futureId);
        checkBookingList(path, userId, "WAITING", waitingId);
        checkBookingList(path, userId, "REJECTED", rejectedId);
        mockMvc.perform(get(path).header(USER_ID_HEADER, userId).param("state", "UNKNOWN"))
                .andExpect(status().isBadRequest());
    }

    private void checkBookingList(String path, Long userId, String state, Long... expectedIds) throws Exception {
        ResultActions result = mockMvc.perform(get(path)
                        .header(USER_ID_HEADER, userId)
                        .param("state", state))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(expectedIds.length));
        for (int i = 0; i < expectedIds.length; i++) {
            result.andExpect(jsonPath("$[" + i + "].id").value(expectedIds[i]));
        }
    }

    private Long createBooking(Long bookerId, Long itemId, LocalDateTime start, LocalDateTime end)
            throws Exception {
        BookingRequestDto request = new BookingRequestDto(itemId, start, end);

        MvcResult result = mockMvc.perform(post("/bookings")
                        .header(USER_ID_HEADER, bookerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();

        String response = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asLong();
    }

    private Long createUser(String name, String email) throws Exception {
        UserDto user = new UserDto(null, name, email);
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated())
                .andReturn();
        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readValue(body, UserDto.class).getId();
    }

    private Long createItem(Long ownerId, String body) throws Exception {
        MvcResult result = mockMvc.perform(post("/items")
                        .header(USER_ID_HEADER, ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
        String response = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readValue(response, ItemDto.class).getId();
    }
}
