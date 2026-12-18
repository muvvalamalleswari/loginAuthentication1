
package com.demo.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.demo.dto.LoginDTO;
import com.demo.model.User;
import com.demo.repository.UserRepository;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String login(LoginDTO loginDTO) {

        Optional<User> userOptional =
                userRepository.findByEmail(loginDTO.getEmail());

        if (userOptional.isEmpty()) {
            return "Invalid email or password";
        }

        User user = userOptional.get();

        boolean passwordMatch =
                passwordEncoder.matches(
                        loginDTO.getPassword(),
                        user.getPassword());

        if (!passwordMatch) {
            return "Invalid email or password";
        }

        return "Login successful";
    }
}
