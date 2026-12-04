package se.yrgo.userservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.userservice.domain.User;

public interface UserRepository extends JpaRepository<Long, User> {
}
