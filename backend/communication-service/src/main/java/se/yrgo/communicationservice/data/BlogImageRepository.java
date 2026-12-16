package se.yrgo.communicationservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.communicationservice.domain.BlogImage;

public interface BlogImageRepository extends JpaRepository<BlogImage, Long> {
    void deleteByIdAndChildId(Long id, Long childId);
}