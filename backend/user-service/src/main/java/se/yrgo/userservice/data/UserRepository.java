package se.yrgo.userservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.userservice.domain.Role;
import se.yrgo.userservice.domain.User;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findAllByRole(Role role);
}
