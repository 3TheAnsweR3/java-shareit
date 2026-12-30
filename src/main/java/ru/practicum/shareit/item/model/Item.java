package ru.practicum.shareit.item.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import ru.practicum.shareit.request.ItemRequest;
import ru.practicum.shareit.user.User;

@Getter
@Setter
@Entity
@Table(name = "items")
@NoArgsConstructor
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    @Column(name = "is_available")
    private boolean available;
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;
    @Transient
    private ItemRequest request;

    public Item(@NonNull String name,
                @NonNull String description,
                boolean available,
                @NonNull User owner) {
        this.name = name;
        this.description = description;
        this.available = available;
        this.owner = owner;
    }

    public void setId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("У вещи уже есть ID");
        }
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        this.id = id;
    }
}
