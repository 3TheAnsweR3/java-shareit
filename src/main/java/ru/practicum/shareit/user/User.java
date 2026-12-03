package ru.practicum.shareit.user;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

/**
 * TODO Sprint add-controllers.
 */
@Setter
@Getter
public class User {
    private Long id;
    private String name;
    private String email;

    public User(@NonNull String name, @NonNull String email) {
        this.name = name;
        this.email = email;
    }

    public void setId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("У пользователя у же есть ID");
        }
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        this.id = id;
    }
}
