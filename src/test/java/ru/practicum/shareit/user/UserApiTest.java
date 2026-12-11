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
       MvcResult result = mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Александр\",\"email\":\"alex55@ya.ru\"}"))
                .andExpect(status().isCreated())
                .andReturn();

       String responseBody = result.getResponse().getContentAsString();

        UserDto createdUser = objectMapper.readValue(responseBody, UserDto.class);
        Long userId = createdUser.getId();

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
    void shouldRejectCreateNewUserWithSameEmail() throws Exception {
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
    void shouldRejectCreateNewUserWithoutEmail() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Андрей\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Возвращает 400 при создании пользователя с email из пробелов")
    void shouldRejectCreateNewUserWithBlankEmail() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Иван\",\"email\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Возвращает 400 при создании пользователя с не правильным форматом email")
    void shouldRejectCreateNewUserWithIncorrectFormatEmail() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Иван\",\"email\":\"ivan\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Должен изменять имя но сохранять ID и Email")
    void shouldChangeNameButSaveIdAndEmail() throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Александр\",\"email\":\"patch_alex55@ya.ru\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        UserDto createdUser = objectMapper.readValue(responseBody, UserDto.class);
        Long userId = createdUser.getId();

        mockMvc.perform(patch("/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Саша\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Саша"))
                .andExpect(jsonPath("$.email").value("patch_alex55@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Должен изменять Email но сохранять ID и Имя")
    void shouldChangeEmailButSaveIdAndName() throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Александр\",\"email\":\"patch_alex66@ya.ru\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        UserDto createdUser = objectMapper.readValue(responseBody, UserDto.class);
        Long userId = createdUser.getId();

        mockMvc.perform(patch("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"patch_alex44@ya.ru\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Александр"))
                .andExpect(jsonPath("$.email").value("patch_alex44@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Должен отклонять изменение Email на некорректный формат")
    void shouldRejectIncorrectFormatEmail() throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Александр\",\"email\":\"patch_valid55@ya.ru\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        UserDto createdUser = objectMapper.readValue(responseBody, UserDto.class);
        Long userId = createdUser.getId();

        mockMvc.perform(patch("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"invalid\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(jsonPath("$.name").value("Александр"))
                .andExpect(jsonPath("$.email").value("patch_valid55@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Должен отклонять изменение на пустой Email")
    void shouldRejectEmptyEmail() throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Александр\",\"email\":\"patch_valid66@ya.ru\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        UserDto createdUser = objectMapper.readValue(responseBody, UserDto.class);
        Long userId = createdUser.getId();

        mockMvc.perform(patch("/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(jsonPath("$.name").value("Александр"))
                .andExpect(jsonPath("$.email").value("patch_valid66@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("")
    void shouldRejectChangeEmailIfItsAlreadyExists() throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Петр\", \"email\":\"petr55@ya.ru\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Анна\", \"email\":\"anna55@ya.ru\"}"))
                .andExpect(status().isCreated());

        String responseBody = result.getResponse().getContentAsString();

        UserDto createdUser = objectMapper.readValue(responseBody, UserDto.class);
        Long userId = createdUser.getId();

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
    @DisplayName("")
    void shouldAllowKeepingCurrentEmailWhenChangingName() throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Алексей\",\"email\":\"aleksey55@ya.ru\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        UserDto createdUser = objectMapper.readValue(responseBody, UserDto.class);
        Long userId = createdUser.getId();

        mockMvc.perform(patch("/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Иван\",\"email\":\"aleksey55@ya.ru\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("aleksey55@ya.ru"))
                .andExpect(jsonPath("$.id").value(userId));
    }

    @Test
    @DisplayName("Должен возвращать 404 при поиске удаленного пользователя")
    void shouldReturnNotFoundIfUserWasDeleted() throws Exception {
        MvcResult result = mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Алексей\",\"email\":\"aleksey22@ya.ru\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();

        UserDto createdUser = objectMapper.readValue(responseBody, UserDto.class);
        Long userId = createdUser.getId();

        mockMvc.perform(delete("/users/{id}", userId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/users/{id}", userId))
                .andExpect(status().isNotFound());
    }



}
