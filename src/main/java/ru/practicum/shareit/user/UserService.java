package ru.practicum.shareit.user;

public interface UserService {

    User createUser(User user);

    User findById(Long id);

    void checkUserExists(Long id);

    User updateUser(Long id, String name, String email);

    void deleteUser(Long id);
}
