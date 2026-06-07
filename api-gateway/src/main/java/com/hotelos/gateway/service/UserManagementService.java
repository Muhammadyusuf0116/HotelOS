package com.hotelos.gateway.service;

import com.hotelos.gateway.model.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserManagementService {

    private final UserService userService;

    public UserManagementService(UserService userService) {
        this.userService = userService;
    }

    public User createUser(User user) {
        return userService.register(user);
    }

    public List<User> getAllUsers() {
        return userService.findAll();
    }

    public User getUserById(Long id) {
        return userService.findById(id);
    }

    public User updateUser(Long id, User details) {
        return userService.updateUser(id, details);
    }

    public void deleteUser(Long id) {
        userService.delete(id);
    }

    public void enableUser(Long id) {
        userService.setEnabled(id, true);
    }

    public void disableUser(Long id) {
        userService.setEnabled(id, false);
    }

    public void resetPassword(Long id, String newPassword) {
        userService.resetPassword(id, newPassword);
    }
}
