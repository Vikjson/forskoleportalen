package se.yrgo.userservice.service;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import se.yrgo.userservice.data.UserRepository;
import se.yrgo.userservice.domain.Role;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.dto.DtoMapper;
import se.yrgo.userservice.dto.UserDto;
import se.yrgo.userservice.error.EntityExistsException;
import se.yrgo.userservice.error.UserNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserDto> findAll(String roleName) {
        List<User> users = new ArrayList<>();
        if (roleName == null || roleName.isBlank()) {
            users = userRepository.findAll();
        } else {
            Role role;
            role = Role.fromString(roleName);
            users = userRepository.findAllByRole(role);
        }

        return users.stream().map(DtoMapper::toDto).toList();
    }

    public UserDto findById(@NonNull Long id) {
        if (id < 1) {
            throw new IllegalArgumentException("Invalid ID parameter");
        }

        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new UserNotFoundException(id);
        }

        return DtoMapper.toDto(user.get());
    }

    public UserDto findByEmail(@NonNull String email) {
        if (email.isBlank()) {
            throw new IllegalArgumentException("Email parameter cannot be empty");
        }

        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            throw new UserNotFoundException(null);
        }

        return DtoMapper.toDto(user.get());
    }

    public UserDto create(@NonNull User user) {
        if (user.getId() != null) {
            throw new IllegalArgumentException("The ID parameter must be null.");
        }

        validateUserBody(user);

        if (checkUserExists(user)) {
            throw new EntityExistsException("User already exists.");
        }

        User created = userRepository.save(user);
        return DtoMapper.toDto(created);
    }

    private boolean checkUserExists(@NonNull User user) {
        Optional<User> found = userRepository.findByEmail(user.getEmail());

        if (found.isEmpty()) {
            return false;
        }

        if (found.get().equals(user)) {
            return true;
        }
        return false;
    }

    private void validateUserBody(@NonNull User user) {
        validateUserEmail(user.getEmail());
        validateName(user.getFirstName());
        validateName(user.getLastName());

        if (user.getPhone() != null) {
            validatePhone(user.getPhone());
        }
    }

    private void validatePhone(String phone) {
        if (phone.isBlank()) {
            throw new IllegalArgumentException("Phone number can't contain only whitespaces.");
        }

        String regex = "[A-Za-z]";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(phone);
        if (matcher.find()) {
            throw new IllegalArgumentException("Alphabetic character(s) not allowed in phone number.");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("First and last name required.");
        }

        String regex = "[\\d!\"@#£¤$%€&/(){}\\[\\]=\\\\?+*|<>.,;:]";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(name);
        if (matcher.find()) {
            throw new IllegalArgumentException("Some character(s) in first or last name not allowed.");
        }
    }

    private void validateUserEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!email.matches(emailRegex)) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new EntityExistsException("Email already registered on an existing user.");
        }
    }
}
