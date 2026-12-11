package ru.practicum.shareit.user;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.EmailAlreadyExistsException;
import ru.practicum.shareit.exception.UserNotFoundException;
import ru.practicum.shareit.exception.UserWithoutEmailException;
import ru.practicum.shareit.user.storage.UserStorage;

@Service
public class UserService {
    private final UserStorage userStorage;

    public UserService(UserStorage userStorage) {
        this.userStorage = userStorage;
    }

    public User makeNewUser(User user) {
        boolean exist = userStorage.existsByEmail(user.getEmail());
        if (exist) {
            throw new EmailAlreadyExistsException("Пользователь с таким Email уже существует!");
        } else {
            return userStorage.saveUser(user);
        }
    }

    public User findById(Long id) {
        User user = userStorage.findById(id);
        if (user == null) {
            throw new UserNotFoundException("Пользователь с ID - " + id + " не найден!");
        }
        return user;
    }

    public User updateUser(Long id, String name, String email) {
        User user = findById(id);
        if (email != null && !email.equals(user.getEmail())) {
            if (userStorage.existsByEmail(email)) {
                throw new EmailAlreadyExistsException("Пользователь с таким Email уже существует!");
            }
        }
        if (email != null && email.isBlank()) {
            throw new UserWithoutEmailException("Email не может быть пустым!");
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
        User result = userStorage.deleteById(id);
        if (result == null) {
            throw new UserNotFoundException("Пользователь с таким ID не найден!");
        }
    }
}
