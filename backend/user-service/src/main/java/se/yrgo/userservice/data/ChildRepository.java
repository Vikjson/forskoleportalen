package se.yrgo.userservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.userservice.domain.Child;

public interface ChildRepository extends JpaRepository<Long, Child> {
}
