package se.yrgo.userservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.userservice.domain.SchoolGroup;

public interface SchoolGroupRepository extends JpaRepository<Long, SchoolGroup> {
}
