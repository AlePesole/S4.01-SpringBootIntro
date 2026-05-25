package cat.itacademy.s04.t01.userapi.service;

import cat.itacademy.s04.t01.userapi.model.User;

import java.util.List;
import java.util.UUID;

public interface UserService {
    User createUser(User user);

    List<User> findAllUsers();

    List<User> findByName(String name);

    User getUserById(UUID id);

    void removeUser(UUID id);
}
