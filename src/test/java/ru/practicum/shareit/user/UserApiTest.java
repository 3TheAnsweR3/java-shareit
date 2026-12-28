package ru.practicum.shareit.user;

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
public class UserApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Создаёт пользователя и возвращает его данные")
    void shouldCreateUserWithGeneratedId() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Иван\",\"email\":\"ivan55@ya.ru\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("ivan55@ya.ru"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    @DisplayName("Возвращает созданного пользователя по ID")
    void shouldReturnCreatedUserById() throws Exception {
        Long userId = createUser("Александр", "alex55@ya.ru");

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Александр"))
                .andExpect(jsonPath("$.email").value("alex55@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Возвращает 404, если пользователь не найден")
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        mockMvc.perform(get("/users/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Возвращает 409 при создании пользователя с занятым email")
    void shouldRejectDuplicateEmail() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Андрей\",\"email\":\"andrey55@ya.ru\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Иван\",\"email\":\"andrey55@ya.ru\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Возвращает 400 при создании пользователя без email")
    void shouldRejectUserWithoutEmail() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Андрей\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Возвращает 400 при создании пользователя с email из пробелов")
    void shouldRejectUserWithBlankEmail() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Иван\",\"email\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Возвращает 400 при создании пользователя с некорректным email")
    void shouldRejectUserWithInvalidEmail() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Иван\",\"email\":\"ivan\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Возвращает 400 при создании пользователя без имени")
    void shouldRejectUserWithoutName() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"pavel33@ya.ru\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Меняет имя и сохраняет ID и email")
    void shouldUpdateOnlyName() throws Exception {
        Long userId = createUser("Александр", "alex22@ya.ru");

        mockMvc.perform(patch("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Саша\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Саша"))
                .andExpect(jsonPath("$.email").value("alex22@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Меняет email и сохраняет ID и имя")
    void shouldUpdateOnlyEmail() throws Exception {
        Long userId = createUser("Александр", "alex66@ya.ru");

        mockMvc.perform(patch("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"alex44@ya.ru\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Александр"))
                .andExpect(jsonPath("$.email").value("alex44@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Отклоняет некорректный email при обновлении")
    void shouldRejectInvalidEmailOnUpdate() throws Exception {
        Long userId = createUser("Александр", "alex33@ya.ru");

        mockMvc.perform(patch("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"alex33\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(jsonPath("$.name").value("Александр"))
                .andExpect(jsonPath("$.email").value("alex33@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Отклоняет пустой email при обновлении")
    void shouldRejectEmptyEmailOnUpdate() throws Exception {
        Long userId = createUser("Александр", "alex88@ya.ru");

        mockMvc.perform(patch("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(jsonPath("$.name").value("Александр"))
                .andExpect(jsonPath("$.email").value("alex88@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Возвращает 409 и сохраняет прежние данные, если email занят")
    void shouldRejectUpdateWithAnotherUsersEmail() throws Exception {
        Long userId = createUser("Петр", "petr55@ya.ru");

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Анна\", \"email\":\"anna55@ya.ru\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Сергей\",\"email\":\"anna55@ya.ru\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Петр"))
                .andExpect(jsonPath("$.email").value("petr55@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Разрешает оставить свой email при смене имени")
    void shouldAllowKeepingCurrentEmailWhenChangingName() throws Exception {
        Long userId = createUser("Алексей", "aleksey55@ya.ru");

        mockMvc.perform(patch("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Иван\",\"email\":\"aleksey55@ya.ru\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("aleksey55@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Нельзя удалить пользователя, у которого есть вещи")
    void shouldNotDeleteUserWithItems() throws Exception {
        Long ownerId = createUser("Иван", "ivan64@ya.ru");

        mockMvc.perform(post("/items")
                        .header("X-Sharer-User-Id", ownerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Дрель\",\"description\":\"Дрель 800 Вт\",\"available\":true}"))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/users/{id}", ownerId))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/users/{id}", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ownerId));

        mockMvc.perform(get("/items").header("X-Sharer-User-Id", ownerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Дрель"));
    }

    @Test
    @DisplayName("Возвращает 404 после удаления пользователя")
    void shouldReturnNotFoundIfUserWasDeleted() throws Exception {
        Long userId = createUser("Алексей", "aleksey22@ya.ru");

        mockMvc.perform(delete("/users/{id}", userId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isNotFound());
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
