package se.yrgo.userservice.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.userservice.data.UserRepository;
import se.yrgo.userservice.domain.Role;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.dto.*;
import se.yrgo.userservice.dto.user.UpdateUserRequest;
import se.yrgo.userservice.dto.user.CreateUserRequest;
import se.yrgo.userservice.dto.user.UserDto;
import se.yrgo.userservice.error.EntityExistsException;
import se.yrgo.userservice.error.EntityNotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserDto> findAll(String roleName) {
        List<User> users;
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
            throw new EntityNotFoundException(String.format("User with ID %d not found.", id));
        }

        return DtoMapper.toDto(user.get());
    }

    public UserDto findByEmail(@NonNull String email) {
        if (email.isBlank()) {
            throw new IllegalArgumentException("Email parameter cannot be empty");
        }

        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            throw new EntityNotFoundException(String.format("User with email %s not found.", email));
        }

        return DtoMapper.toDto(user.get());
    }

    public UserDto update(@NonNull Long id, @NonNull UpdateUserRequest request, @NotBlank @Email String callerEmail) {
        User caller = userRepository.findByEmail(callerEmail.toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        boolean isAdmin = caller.getRole() == Role.ADMIN;
        boolean isSelf = caller.getId().equals(id);

        if (!isAdmin && !isSelf) {
            throw new AccessDeniedException("Users are only allowed to update their own profile.");
        }

        User existing = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found. Unable to update."));

        if (request.firstName() != null) {
            validateName(request.firstName());
            existing.setFirstName(request.firstName());
        }

        if (request.lastName() != null) {
            validateName(request.lastName());
            existing.setLastName(request.lastName());
        }

        if (request.phone() != null) {
            validatePhone(request.phone());
            existing.setPhone(request.phone());
        }

        if (request.password() != null) {
            //In a real application, change of password would be done in a more secure way.
            validatePassword(request.password());
            existing.setPasswordHash(passwordEncoder.encode(request.password()));
        }

        var created = userRepository.save(existing);
        return DtoMapper.toDto(created);
    }


    public UserDto create(@NonNull CreateUserRequest request) {
        validateUserRequestBody(request);

        if (checkUserExists(request.email())) {
            throw new EntityExistsException("User already exists.");
        }

        User created = userRepository.save(new User(
                request.email(), passwordEncoder.encode(request.password()),
                request.firstName(), request.lastName(), request.phone(), request.role()
        ));

        return DtoMapper.toDto(created);
    }

    private boolean checkUserExists(@NonNull String email) {
        Optional<User> found = userRepository.findByEmail(email);

        if (found.isEmpty()) {
            return false;
        }

        return true;
    }


    private void validateUserRequestBody(@NonNull CreateUserRequest request) {
        validateUserEmail(request.email());
        validateName(request.firstName());
        validateName(request.lastName());
        validatePassword(request.password());

        if (request.phone() != null) {
            validatePhone(request.phone());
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
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password must not be blank.");
        }

        if (password.length() < 6) {
            throw new IllegalArgumentException("Password has to be at least 6 characters.");
        }
    }

    public void delete(Long id) {
        User user = userRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Deletion failed: User does not exist."));

//        childRepository.findByParentsId(id).forEach(c -> c.getParents().remove(user));
//        classRepository.findByTeachersId(id).forEach(c -> c.getTeachers().remove(user));

        userRepository.delete(user);
    }

    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
    }

    public User createGuardian(@Valid NewGuardian newGuardian) {
        User user = new User(
                newGuardian.email(),
                passwordEncoder.encode(newGuardian.password()),
                newGuardian.firstName(),
                newGuardian.lastName(),
                newGuardian.phone(),
                Role.PARENT);

        validateUserEmail(user.getEmail());
        validateName(user.getFirstName());
        validateName(user.getLastName());
        if (user.getPhone() != null) {
            validatePhone(user.getPhone());
        }

        if (checkUserExists(user.getEmail())) {
            throw new IllegalArgumentException("Guardian is already registered.");
        }

        return userRepository.save(user);
    }
}
