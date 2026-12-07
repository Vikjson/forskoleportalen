package se.yrgo.userservice.service;

import org.springframework.stereotype.Service;
import se.yrgo.userservice.data.UserRepository;
import se.yrgo.userservice.domain.Role;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.dto.DtoMapper;
import se.yrgo.userservice.dto.UserDto;
import se.yrgo.userservice.error.UserNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserDto> findAll(String roleName) {
        List<User> users = new ArrayList<>();
        if (roleName == null || roleName.isEmpty()) {
            users = userRepository.findAll();
        } else {
            Role role;
            role = Role.fromString(roleName);
            users = userRepository.findAllByRole(role);
        }

        return users.stream().map(DtoMapper::toDto).toList();
    }

    public UserDto findById(Long id) {
        if (id < 1) {
            throw new IllegalArgumentException("Invalid ID parameter");
        }

        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new UserNotFoundException(id);
        }

        return DtoMapper.toDto(user.get());
    }
}
