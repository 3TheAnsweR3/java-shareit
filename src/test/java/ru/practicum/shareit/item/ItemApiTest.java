package ru.practicum.shareit.item;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.practicum.shareit.exception.ItemNotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.dto.UserDto;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ItemApiTest {
    private static final String USER_ID_HEADER = "X-Sharer-User-Id";
    private static final String DRILL =
            "{\"name\":\"Дрель\",\"description\":\"Дрель 800 Вт\",\"available\":true}";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Создаёт вещь и возвращает её с присвоенным ID")
    void shouldCreateItemWithGeneratedId() throws Exception {
        Long userId = createUser("Сергей", "sergey55@ya.ru");

        mockMvc.perform(post("/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header(USER_ID_HEADER, userId)
                        .content(DRILL))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Дрель"))
                .andExpect(jsonPath("$.description").value("Дрель 800 Вт"))
                .andExpect(jsonPath("$.available").value(true))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    @DisplayName("Отклоняет создание вещи без заголовка и с неизвестным владельцем")
    void shouldRequireExistingOwner() throws Exception {
        mockMvc.perform(post("/items").contentType(MediaType.APPLICATION_JSON).content(DRILL))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/items")
                        .header(USER_ID_HEADER, Long.MAX_VALUE)
                        .contentType(MediaType.APPLICATION_JSON).content(DRILL))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Проверяет название, описание и доступность при создании вещи")
    void shouldRejectIncompleteItem() throws Exception {
        Long ownerId = createUser("Ольга", "olga33@ya.ru");
        String[] requests = {
                "{\"description\":\"Дрель 800 Вт\",\"available\":true}",
                "{\"name\":\"  \",\"description\":\"Дрель 800 Вт\",\"available\":true}",
                "{\"name\":\"Дрель\",\"available\":true}",
                "{\"name\":\"Дрель\",\"description\":\"\",\"available\":true}",
                "{\"name\":\"Дрель\",\"description\":\"Дрель 800 Вт\"}"
        };
        for (String body : requests) {
            mockMvc.perform(post("/items")
                            .header(USER_ID_HEADER, ownerId)
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    @DisplayName("Другой пользователь может прочитать вещь, но не может её изменить")
    void shouldAllowReadingButRejectEditingAnotherUsersItem() throws Exception {
        Long ownerId = createUser("Иван", "ivan22@ya.ru");
        Long otherId = createUser("Алексей", "aleksey44@ya.ru");
        Long itemId = createItem(ownerId, DRILL);

        mockMvc.perform(patch("/items/{id}", itemId)
                        .header(USER_ID_HEADER, otherId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Пила\"}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/items/{id}", itemId).header(USER_ID_HEADER, otherId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(itemId))
                .andExpect(jsonPath("$.name").value("Дрель"));
    }

    @Test
    @DisplayName("Сохраняет изменения отдельных полей вещи, включая available=false")
    void shouldUpdateOnlyProvidedFields() throws Exception {
        Long ownerId = createUser("Мария", "maria55@ya.ru");
        Long itemId = createItem(ownerId, DRILL);
        mockMvc.perform(patch("/items/{id}", itemId)
                        .header(USER_ID_HEADER, ownerId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"available\":false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Дрель"))
                .andExpect(jsonPath("$.description").value("Дрель 800 Вт"))
                .andExpect(jsonPath("$.available").value(false));
        mockMvc.perform(patch("/items/{id}", itemId)
                        .header(USER_ID_HEADER, ownerId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Перфоратор\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(patch("/items/{id}", itemId)
                        .header(USER_ID_HEADER, ownerId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"description\":\"900 Вт\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/items/{id}", itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(itemId))
                .andExpect(jsonPath("$.name").value("Перфоратор"))
                .andExpect(jsonPath("$.description").value("900 Вт"))
                .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    @DisplayName("Отклоняет ошибочное изменение целиком и требует заголовок владельца")
    void shouldKeepItemAfterInvalidUpdate() throws Exception {
        Long ownerId = createUser("Андрей", "andrey33@ya.ru");
        Long itemId = createItem(ownerId, DRILL);
        mockMvc.perform(patch("/items/{id}", itemId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"available\":false}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(patch("/items/{id}", itemId)
                        .header(USER_ID_HEADER, ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Пила\",\"description\":\" \"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/items/{id}", itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Дрель"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @DisplayName("Возвращает 404 при чтении и изменении неизвестной вещи")
    void shouldReturnNotFoundForMissingItem() throws Exception {
        Long ownerId = createUser("Дмитрий", "dmitry77@ya.ru");
        mockMvc.perform(get("/items/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(result -> assertInstanceOf(ItemNotFoundException.class, result.getResolvedException()));
        mockMvc.perform(patch("/items/{id}", Long.MAX_VALUE)
                        .header(USER_ID_HEADER, ownerId)
                        .contentType(MediaType.APPLICATION_JSON).content(DRILL))
                .andExpect(status().isNotFound())
                .andExpect(result -> assertInstanceOf(ItemNotFoundException.class, result.getResolvedException()));
    }

    @Test
    @DisplayName("Возвращает только вещи владельца, включая недоступные")
    void shouldReturnOnlyOwnersItems() throws Exception {
        Long ownerId = createUser("Николай", "nikolay22@ya.ru");
        Long otherId = createUser("Анна", "anna44@ya.ru");
        Long itemId = createItem(ownerId,
                "{\"name\":\"Пила\",\"description\":\"Ручная\",\"available\":false}");

        mockMvc.perform(get("/items").header(USER_ID_HEADER, otherId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        createItem(otherId, DRILL);
        mockMvc.perform(get("/items").header(USER_ID_HEADER, ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(itemId))
                .andExpect(jsonPath("$[0].available").value(false));
    }

    @Test
    @DisplayName("Ищет доступные вещи по названию и описанию без учёта регистра")
    void shouldSearchAvailableItems() throws Exception {
        Long ownerId = createUser("Александр", "alex77@ya.ru");
        Long readerId = createUser("Елена", "elena55@ya.ru");
        Long itemId = createItem(ownerId,
                "{\"name\":\"Шуруповёрт\",\"description\":\"Аккумуляторный\",\"available\":true}");
        createItem(ownerId,
                "{\"name\":\"Шуруповёрт\",\"description\":\"Аккумуляторный\",\"available\":false}");

        for (String text : new String[]{"РУПО", "кКуМуля"}) {
            mockMvc.perform(get("/items/search").param("text", text).header(USER_ID_HEADER, readerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(itemId));
        }
        for (String text : new String[]{"", "  ", "велосипед"}) {
            mockMvc.perform(get("/items/search").param("text", text).header(USER_ID_HEADER, readerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isEmpty());
        }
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
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn();
        String response = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readValue(response, ItemDto.class).getId();
    }
}
