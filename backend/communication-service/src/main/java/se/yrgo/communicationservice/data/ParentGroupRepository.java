package se.yrgo.communicationservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.communicationservice.domain.ParentGroup;

/**
 * Mottagargrupper till utskick.
 */

public interface ParentGroupRepository extends JpaRepository<ParentGroup, Long> {
}
