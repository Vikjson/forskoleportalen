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
            throw new IllegalArgumentException("Ogiltig ID-parameter");
        }

        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new EntityNotFoundException(String.format("Användare med ID %d hittades inte.", id));
        }

        return DtoMapper.toDto(user.get());
    }

    public UserDto findByEmail(@NonNull String email) {
        if (email.isBlank()) {
            throw new IllegalArgumentException("E-postadress saknas.");
        }

        Optional<User> user = userRepository.findByEmail(email);
        if (user.isEmpty()) {
            throw new EntityNotFoundException(String.format("Användare med e-postadress %s hittades inte.", email));
        }

        return DtoMapper.toDto(user.get());
    }

    public UserDto update(@NonNull Long id, @NonNull UpdateUserRequest request, @NotBlank @Email String callerEmail) {
        User caller = userRepository.findByEmail(callerEmail.toLowerCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        boolean isAdmin = caller.getRole() == Role.ADMIN;
        boolean isSelf = caller.getId().equals(id);

        if (!isAdmin && !isSelf) {
            throw new AccessDeniedException("Användare får endast uppdatera sina egna användaruppgifter.");
        }

        User existing = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Användaren hittades inte. Kunde inte uppdatera."));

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
            throw new EntityExistsException("Användare finns redan.");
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
            throw new IllegalArgumentException("Telefonnumret kan inte bestå av endast blanksteg.");
        }

        String regex = "[A-Za-z]";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(phone);
        if (matcher.find()) {
            throw new IllegalArgumentException("Inga alfabetiska tecken är tillåtna i telefonnumret.");
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("För- och efternamn krävs.");
        }

        String regex = "[\\d!\"@#£¤$%€&/(){}\\[\\]=\\\\?+*|<>.,;:]";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(name);
        if (matcher.find()) {
            throw new IllegalArgumentException("Namnet innehöll otillåtna tecken.");
        }
    }

    private void validateUserEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-postadress krävs.");
        }

        String emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        if (!email.matches(emailRegex)) {
            throw new IllegalArgumentException("Ogiltigt format på e-postadress.");
        }
    }

    private void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Lösenordet får inte vava tomt.");
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException("Lösenordet måste vara minst 8 tecken långt.");
        }
    }

    public void delete(Long id) {
        User user = userRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Användaren existerar inte."));

//        childRepository.findByParentsId(id).forEach(c -> c.getParents().remove(user));
//        classRepository.findByTeachersId(id).forEach(c -> c.getTeachers().remove(user));

        userRepository.delete(user);
    }

    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Användare hittades inte."));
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
            throw new IllegalArgumentException("Vårdnadshavare redan registrerad.");
        }

        return userRepository.save(user);
    }
}
