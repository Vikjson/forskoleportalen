package se.yrgo.communicationservice.data;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.communicationservice.domain.BlogPost;

import java.util.List;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {

    /**
     * Alla inlägg om ett barn, nyast först.
     */
    List<BlogPost> findByChildIdOrderByCreatedAtDesc(Long childId);
}