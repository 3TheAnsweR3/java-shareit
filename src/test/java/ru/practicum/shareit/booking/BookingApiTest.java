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
import ru.practicum.shareit.booking.dto.BookingRequestDto;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.dto.UserDto;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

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
