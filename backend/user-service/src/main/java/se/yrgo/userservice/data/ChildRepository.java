package se.yrgo.userservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import se.yrgo.userservice.domain.Child;

import java.util.List;

public interface ChildRepository extends JpaRepository<Child, Long> {
    List<Child> findByGuardians_Id(Long guardianId);
    List<Child> findDistinctByEnrolledClass_Teachers_Id(Long teacherId);
    List<Child> findByEnrolledClass_Id_OrderByFirstName(Long classId);
}
