package ru.practicum.shareit.user;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.EmailAlreadyExistsException;
import ru.practicum.shareit.exception.InvalidDataException;
import ru.practicum.shareit.exception.UserNotFoundException;
import ru.practicum.shareit.user.storage.UserStorage;

@Service
public class UserService {
    private final UserStorage userStorage;

    public UserService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    public User createUser(User user) {
        if (userStorage.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException("Пользователь с таким email уже существует");
        }
        return userStorage.saveUser(user);
    }

    public User findById(Long id) {
        User user = userStorage.findById(id);
        if (user == null) {
            throw new UserNotFoundException("Пользователь с ID " + id + " не найден");
        }
        return user;
    }

    public void checkUserExists(Long id) {
        findById(id);
    }

    public User updateUser(Long id, String name, String email) {
        User user = findById(id);
        if (name != null && name.isBlank()) {
            throw new InvalidDataException("Имя не может быть пустым");
        }
        if (email != null && email.isBlank()) {
            throw new InvalidDataException("Email не может быть пустым");
        }
        if (email != null && !email.equals(user.getEmail()) && userStorage.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Пользователь с таким email уже существует");
        }
        if (name != null) {
            user.setName(name);
        }
        if (email != null) {
            user.setEmail(email);
        }
        return user;
    }

    public void deleteUser(Long id) {
        if (userStorage.deleteById(id) == null) {
            throw new UserNotFoundException("Пользователь с ID " + id + " не найден");
        }
    }
}
