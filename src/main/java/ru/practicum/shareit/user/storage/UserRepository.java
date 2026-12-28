package ru.practicum.shareit.user.storage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.practicum.shareit.user.User;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    @Query(value = """
            SELECT EXISTS (SELECT 1 FROM items WHERE owner_id = :userId)
                OR EXISTS (SELECT 1 FROM bookings WHERE booker_id = :userId)
                OR EXISTS (SELECT 1 FROM comments WHERE author_id = :userId)
                OR EXISTS (SELECT 1 FROM requests WHERE requestor_id = :userId)
            """, nativeQuery = true)
    boolean hasRelatedRecords(@Param("userId") Long userId);
}
