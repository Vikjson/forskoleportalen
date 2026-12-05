package se.yrgo.userservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.userservice.domain.SchoolClass;

public interface SchoolClassRepository extends JpaRepository<Long, SchoolClass> {
}
