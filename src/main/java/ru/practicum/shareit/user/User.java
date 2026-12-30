package ru.practicum.shareit.user;

import jakarta.persistence.*;
import lombok.*;

@Setter
@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;

    public User(@NonNull String name, @NonNull String email) {
        this.name = name;
        this.email = email;
    }

    public void setId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("У пользователя уже есть ID");
        }
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        this.id = id;
    }
}
