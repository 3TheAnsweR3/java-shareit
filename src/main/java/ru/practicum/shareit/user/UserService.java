package ru.practicum.shareit.user;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.EmailAlreadyExistsException;
import ru.practicum.shareit.exception.UserNotFoundException;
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
}
