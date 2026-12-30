package ru.practicum.shareit.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.shareit.exception.EmailAlreadyExistsException;
import ru.practicum.shareit.exception.InvalidDataException;
import ru.practicum.shareit.exception.UserDeletionException;
import ru.practicum.shareit.exception.UserNotFoundException;
import ru.practicum.shareit.user.storage.UserRepository;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User createUser(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new EmailAlreadyExistsException("Пользователь с таким email уже существует");
        }
        return userRepository.save(user);
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с ID " + id + " не найден"));
    }

    @Override
    public void checkUserExists(Long id) {
        findById(id);
    }

    @Override
    public User updateUser(Long id, String name, String email) {
        User user = findById(id);
        if (name != null && name.isBlank()) {
            throw new InvalidDataException("Имя не может быть пустым");
        }
        if (email != null && email.isBlank()) {
            throw new InvalidDataException("Email не может быть пустым");
        }
        if (email != null && !email.equals(user.getEmail()) && userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Пользователь с таким email уже существует");
        }
        if (name != null) {
            user.setName(name);
        }
        if (email != null) {
            user.setEmail(email);
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        checkUserExists(id);
        if (userRepository.hasRelatedRecords(id)) {
            throw new UserDeletionException("Нельзя удалить пользователя, у которого есть связанные записи");
        }
        userRepository.deleteById(id);
    }
}
