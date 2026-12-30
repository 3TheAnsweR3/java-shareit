package ru.practicum.shareit.booking;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "bookings")
@NoArgsConstructor
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "start_date")
    private LocalDateTime start;
    @Column(name = "end_date")
    private LocalDateTime end;
    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;
    @ManyToOne
    @JoinColumn(name = "booker_id")
    private User booker;
    @Enumerated(EnumType.STRING)
    @Setter
    private BookingStatus status = BookingStatus.WAITING;

    public Booking(@NonNull LocalDateTime start, @NonNull LocalDateTime end, @NonNull Item item, @NonNull User booker) {
        if (!start.isBefore(end)) {
            throw new IllegalArgumentException("Начало бронирования должно быть раньше окончания");
        }
        this.start = start;
        this.end = end;
        this.item = item;
        this.booker = booker;
    }

    public void setId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("У бронирования уже есть ID");
        }
        if (id == null) {
            throw new IllegalArgumentException("ID не может быть null");
        }
        this.id = id;
    }
}
