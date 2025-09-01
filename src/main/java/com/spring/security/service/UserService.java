package com.spring.security.service;

import com.spring.security.model.Role;
import com.spring.security.model.User;
import com.spring.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Log4j2
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        log.info("Fetching all users");
        List<User> users = userRepository.findAll();
        log.info("Found {} users", users.size());
        return users;
    }

    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        log.info("Fetching users with pagination: {}", pageable);
        return userRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long id) {
        log.info("Fetching user by id: {}", id);
        return userRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByUsername(String username) {
        log.info("Fetching user by username: {}", username);
        return userRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        log.info("Fetching user by email: {}", email);
        return userRepository.findByEmail(email);
    }

    public User createUser(User user) {
        log.info("Creating new user: {}", user.getUsername());

        // Validate unique constraints
        if (userRepository.existsByUsername(user.getUsername())) {
            log.error("Username already exists: {}", user.getUsername());
            throw new RuntimeException("Username already exists");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            log.error("Email already exists: {}", user.getEmail());
            throw new RuntimeException("Email already exists");
        }

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Set default role if none assigned
        if (user.getRoles().isEmpty()) {
            user.addRole(Role.USER);
        }

        User savedUser = userRepository.save(user);
        log.info("User created successfully with id: {}", savedUser.getId());
        return savedUser;
    }

    public User updateUser(User user) {
        log.info("Updating user: {}", user.getId());

        Optional<User> existingUser = userRepository.findById(user.getId());
        if (existingUser.isEmpty()) {
            log.error("User not found for update: {}", user.getId());
            throw new RuntimeException("User not found");
        }

        User userToUpdate = existingUser.get();

        // Check if username is being changed and is unique
        if (!userToUpdate.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(user.getUsername())) {
                log.error("Username already exists during update: {}", user.getUsername());
                throw new RuntimeException("Username already exists");
            }
        }

        // Check if email is being changed and is unique
        if (!userToUpdate.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(user.getEmail())) {
                log.error("Email already exists during update: {}", user.getEmail());
                throw new RuntimeException("Email already exists");
            }
        }

        // Update fields
        userToUpdate.setUsername(user.getUsername());
        userToUpdate.setEmail(user.getEmail());
        userToUpdate.setFirstName(user.getFirstName());
        userToUpdate.setLastName(user.getLastName());
        userToUpdate.setPhoneNumber(user.getPhoneNumber());
        userToUpdate.setEnabled(user.isEnabled());
        userToUpdate.setRoles(user.getRoles());

        // Update password only if provided
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            userToUpdate.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        User updatedUser = userRepository.save(userToUpdate);
        log.info("User updated successfully: {}", updatedUser.getId());
        return updatedUser;
    }

    public void deleteUser(Long id) {
        log.info("Deleting user: {}", id);

        if (!userRepository.existsById(id)) {
            log.error("User not found for deletion: {}", id);
            throw new RuntimeException("User not found");
        }

        userRepository.deleteById(id);
        log.info("User deleted successfully: {}", id);
    }

    public void enableUser(Long id) {
        log.info("Enabling user: {}", id);
        updateUserStatus(id, true);
    }

    public void disableUser(Long id) {
        log.info("Disabling user: {}", id);
        updateUserStatus(id, false);
    }

    private void updateUserStatus(Long id, boolean enabled) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setEnabled(enabled);
            userRepository.save(user);
            log.info("User {} status updated to: {}", id, enabled);
        } else {
            log.error("User not found for status update: {}", id);
            throw new RuntimeException("User not found");
        }
    }

    @Transactional(readOnly = true)
    public List<User> searchUsers(String keyword) {
        log.info("Searching users with keyword: {}", keyword);
        return userRepository.searchUsers(keyword);
    }

    @Transactional(readOnly = true)
    public Page<User> searchUsers(String keyword, Pageable pageable) {
        log.info("Searching users with keyword and pagination: {}", keyword);
        return userRepository.searchUsersWithPagination(keyword, pageable);
    }

    @Transactional(readOnly = true)
    public List<User> getUsersByRole(Role role) {
        log.info("Fetching users by role: {}", role);
        return userRepository.findByRole(role);
    }

    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public long getTotalUsers() {
        return userRepository.count();
    }

    @Transactional(readOnly = true)
    public long getEnabledUsersCount() {
        return userRepository.countEnabledUsers();
    }

    @Transactional(readOnly = true)
    public long getDisabledUsersCount() {
        return userRepository.countDisabledUsers();
    }
}
