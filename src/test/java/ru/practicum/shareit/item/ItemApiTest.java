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
import ru.practicum.shareit.user.dto.UserDto;

import java.nio.charset.StandardCharsets;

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

}
