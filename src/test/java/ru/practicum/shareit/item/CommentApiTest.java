package ru.practicum.shareit.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.storage.ItemRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.storage.UserRepository;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CommentApiTest {
    private static final String USER_ID_HEADER = "X-Sharer-User-Id";
    private static final String COMMENT = "{\"text\":\"Дрель работает хорошо\"}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private BookingRepository bookingRepository;

    private User owner;
    private User booker;
    private Item drill;
    private LocalDateTime now;

    @BeforeEach
    void setUp() {
        owner = userRepository.save(new User("Иван", "ivan61@ya.ru"));
        booker = userRepository.save(new User("Мария", "maria62@ya.ru"));
        drill = itemRepository.save(new Item("Дрель", "Дрель 800 Вт", true, owner));
        now = LocalDateTime.now();
    }

    @Test
    @DisplayName("Арендатор оставляет отзыв после окончания аренды")
    void shouldCreateCommentAfterBookingEnds() throws Exception {
        saveBooking(now.minusDays(2), now.minusDays(1), BookingStatus.APPROVED);

        String response = createComment(drill, booker, COMMENT)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.text").value("Дрель работает хорошо"))
                .andExpect(jsonPath("$.authorName").value("Мария"))
                .andExpect(jsonPath("$.created").isNotEmpty())
                .andReturn().getResponse().getContentAsString();

        long commentId = objectMapper.readTree(response).get("id").asLong();
        entityManager.flush();
        entityManager.clear();
        Comment savedComment = entityManager.find(Comment.class, commentId);
        assertEquals(drill.getId(), savedComment.getItem().getId());
        assertEquals(booker.getId(), savedComment.getAuthor().getId());
        assertEquals("Дрель работает хорошо", savedComment.getText());
    }

    @Test
    @DisplayName("Нельзя оставить отзыв до окончания аренды")
    void shouldRejectCommentBeforeBookingEnds() throws Exception {
        saveBooking(now.minusDays(1), now.plusDays(1), BookingStatus.APPROVED);

        createComment(drill, booker, COMMENT).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Отклонённая заявка не даёт права оставить отзыв")
    void shouldRejectCommentAfterRejectedBooking() throws Exception {
        saveBooking(now.minusDays(2), now.minusDays(1), BookingStatus.REJECTED);

        createComment(drill, booker, COMMENT).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Нельзя оставить отзыв по чужому бронированию")
    void shouldRejectCommentFromAnotherUser() throws Exception {
        saveBooking(now.minusDays(2), now.minusDays(1), BookingStatus.APPROVED);
        User anotherUser = userRepository.save(new User("Павел", "pavel63@ya.ru"));

        createComment(drill, anotherUser, COMMENT).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Аренда одной вещи не даёт права оставить отзыв о другой")
    void shouldRejectCommentForAnotherItem() throws Exception {
        saveBooking(now.minusDays(2), now.minusDays(1), BookingStatus.APPROVED);
        Item hammer = itemRepository.save(new Item("Молоток", "Стальной", true, owner));

        createComment(hammer, booker, COMMENT).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Нельзя оставить отзыв без текста или из одних пробелов")
    void shouldRejectBlankComment() throws Exception {
        saveBooking(now.minusDays(2), now.minusDays(1), BookingStatus.APPROVED);

        createComment(drill, booker, "{}").andExpect(status().isBadRequest());
        createComment(drill, booker, "{\"text\":\"  \"}").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("В карточке вещи видны все отзывы с именами авторов")
    void shouldShowCommentsInItem() throws Exception {
        saveBooking(now.minusDays(4), now.minusDays(3), BookingStatus.APPROVED);
        createComment(drill, booker, COMMENT).andExpect(status().isCreated());

        User pavel = userRepository.save(new User("Павел", "pavel63@ya.ru"));
        Booking booking = new Booking(now.minusDays(2), now.minusDays(1), drill, pavel);
        booking.setStatus(BookingStatus.APPROVED);
        bookingRepository.save(booking);
        createComment(drill, pavel, "{\"text\":\"Удобная дрель\"}").andExpect(status().isCreated());

        mockMvc.perform(get("/items/{itemId}", drill.getId()).header(USER_ID_HEADER, booker.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comments.length()").value(2))
                .andExpect(jsonPath("$.comments[0].id").isNumber())
                .andExpect(jsonPath("$.comments[0].created").isNotEmpty())
                .andExpect(jsonPath("$.comments[0].authorName").value("Мария"))
                .andExpect(jsonPath("$.comments[0].text").value("Дрель работает хорошо"))
                .andExpect(jsonPath("$.comments[1].authorName").value("Павел"))
                .andExpect(jsonPath("$.comments[1].text").value("Удобная дрель"));
    }

    @Test
    @DisplayName("В списке владельца у каждой вещи только свои отзывы")
    void shouldShowCommentsForEachOwnerItem() throws Exception {
        saveBooking(now.minusDays(2), now.minusDays(1), BookingStatus.APPROVED);
        createComment(drill, booker, COMMENT).andExpect(status().isCreated());
        Item hammer = itemRepository.save(new Item("Молоток", "Стальной", true, owner));

        String drillPath = "$[?(@.id == " + drill.getId() + ")].comments";
        String hammerPath = "$[?(@.id == " + hammer.getId() + ")].comments";
        mockMvc.perform(get("/items").header(USER_ID_HEADER, owner.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath(drillPath + "[*].authorName", contains("Мария")))
                .andExpect(jsonPath(drillPath + "[*].text", contains("Дрель работает хорошо")))
                .andExpect(jsonPath(hammerPath, contains(empty())));

        mockMvc.perform(get("/items/{itemId}", hammer.getId()).header(USER_ID_HEADER, booker.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comments").isArray())
                .andExpect(jsonPath("$.comments").isEmpty());
    }

    private void saveBooking(LocalDateTime start, LocalDateTime end, BookingStatus status) {
        Booking booking = new Booking(start, end, drill, booker);
        booking.setStatus(status);
        bookingRepository.save(booking);
    }

    private ResultActions createComment(Item item, User author, String body) throws Exception {
        return mockMvc.perform(post("/items/{itemId}/comment", item.getId())
                .header(USER_ID_HEADER, author.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
