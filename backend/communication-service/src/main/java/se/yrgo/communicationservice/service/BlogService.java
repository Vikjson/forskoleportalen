package se.yrgo.communicationservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.communicationservice.client.UserServiceClient;
import se.yrgo.communicationservice.data.BlogPostRepository;
import se.yrgo.communicationservice.domain.BlogPost;
import se.yrgo.communicationservice.dto.BlogPostDto;
import se.yrgo.communicationservice.dto.BlogPostRequest;
import se.yrgo.communicationservice.security.CurrentUser;

import java.util.List;

@Service
@Transactional
public class BlogService {

    private final BlogPostRepository repository;
    private final UserServiceClient userServiceClient;

    public BlogService(BlogPostRepository repository, UserServiceClient userServiceClient) {
        this.repository = repository;
        this.userServiceClient = userServiceClient;
    }

    /** Alla inlägg om ett barn. Kastar 403 om användaren inte har behörighet.
     * Bara förälder till barnet eller lärare på barnets avdelning eller admin ska kunna se.
     */
    @Transactional(readOnly = true)
    public List<BlogPostDto> findByChild(Long childId) {
        userServiceClient.getChild(childId);
        return repository.findByChildIdOrderByCreatedAtDesc(childId).stream()
                .map(BlogPostDto::from)
                .toList();
    }

    public BlogPostDto create(BlogPostRequest request) {
        userServiceClient.getChild(request.childId());

        BlogPost post = new BlogPost();
        post.setChildId(request.childId());
        post.setTitle(request.title());
        post.setContent(request.content());
        post.setImageUrl(request.imageUrl());
        post.setAuthorId(CurrentUser.id());
        post.setAuthorName(CurrentUser.name());
        return BlogPostDto.from(repository.save(post));
    }

    public void delete(Long id) {
        BlogPost post = getOrThrow(id);
        userServiceClient.getChild(post.getChildId());
        repository.delete(post);
    }

    private BlogPost getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inlägget finns inte"));
    }
}