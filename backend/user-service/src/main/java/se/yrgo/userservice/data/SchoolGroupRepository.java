package se.yrgo.userservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.userservice.domain.SchoolGroup;

import java.util.List;

public interface SchoolGroupRepository extends JpaRepository<SchoolGroup, Long> {
    List<SchoolGroup> findAllByOrderByClassNameAsc();

    List<SchoolGroup> findByClassName(String className);
}
