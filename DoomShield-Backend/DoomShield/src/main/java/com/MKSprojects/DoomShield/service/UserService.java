package com.MKSprojects.DoomShield.service;

import com.MKSprojects.DoomShield.entity.User;
import com.MKSprojects.DoomShield.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepository;

    // save user
    public User saveUser(User user){
        // Trim spaces to prevent hidden-character issues
        user.setEmail(user.getEmail().trim());
        user.setPassword(user.getPassword().trim());
        return userRepository.save(user);
    }

    // get all users
    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    // get user by id
    public User getUserById(Long id){
        return userRepository.findById(id).orElse(null);
    }

    // delete user
    public void deleteUser(Long id){
        userRepository.deleteById(id);
    }
    public User updateUser(Long id, User user){
        User existingUser = userRepository.findById(id).orElse(null);

        if(existingUser != null){
            existingUser.setName(user.getName());
            existingUser.setEmail(user.getEmail());
            existingUser.setPassword(user.getPassword());
            existingUser.setRole(user.getRole());
            return userRepository.save(existingUser);
        }

        return null;
    }
    public User login(String email, String password) {
        // Trim spaces from input
        if (email == null || password == null) return null;
        email = email.trim();
        password = password.trim();

        // Fetch user case-insensitively
        Optional<User> optionalUser = userRepository.findByEmailIgnoreCase(email);
        if (optionalUser.isEmpty()) return null;

        User user = optionalUser.get();

        // Trim stored password in DB
        String dbPassword = user.getPassword() != null ? user.getPassword().trim() : null;
        if (dbPassword == null) return null;

        // Compare passwords
        if (dbPassword.equals(password)) {
            return user;
        }

        // If password does not match
        return null;
    }
}