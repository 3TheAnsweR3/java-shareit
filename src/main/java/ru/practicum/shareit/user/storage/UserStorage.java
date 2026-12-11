package ru.practicum.shareit.user.storage;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.user.User;

import java.util.HashMap;
import java.util.Map;

@Repository
public class UserStorage {
    Map<Long, User> map = new HashMap<>();

    private Long countId = 1L;

    public User saveUser(User user) {
        user.setId(countId);
        map.put(countId, user);
        countId++;
        return user;
    }

    public User findById(Long id) {
        return map.get(id);
    }

    public boolean existsByEmail(String email) {
        for (User user : map.values()) {
            String contain = user.getEmail();
            if (contain.equals(email)) {
                return true;
            }
        }
        return false;
    }

    public User deleteById(Long id) {
        return map.remove(id);
    }
}
