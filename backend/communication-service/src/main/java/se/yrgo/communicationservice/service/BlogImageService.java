package se.yrgo.communicationservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.communicationservice.client.UserServiceClient;
import se.yrgo.communicationservice.data.BlogImageRepository;
import se.yrgo.communicationservice.domain.BlogImage;
import se.yrgo.communicationservice.dto.BlogImageDto;
import se.yrgo.communicationservice.security.CurrentUser;

import java.io.IOException;
import java.util.List;

@Service
@Transactional
public class BlogImageService {

    private static final List<String> ALLOWED_TYPES = List.of("image/jpeg", "image/png", "image/webp");

    private final BlogImageRepository repository;
    private final UserServiceClient userServiceClient;
    private static final String URL_PREFIX = "/api/blog/images/";

    public BlogImageService(BlogImageRepository repository, UserServiceClient userServiceClient) {
        this.repository = repository;
        this.userServiceClient = userServiceClient;
    }

    public BlogImageDto upload(Long childId, MultipartFile file) throws IOException {
        userServiceClient.getChild(childId);

        String contentType = file.getContentType();
        if (file.isEmpty() || contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Bilden måste vara i formatet JPEG, PNG eller WebP");
        }

        BlogImage saved = repository.save(
                new BlogImage(childId, contentType, file.getBytes(), CurrentUser.id()));
        return new BlogImageDto(URL_PREFIX + saved.getId());
    }

    /** Throws 403 if the user does not have access to the child in the image. */
    @Transactional(readOnly = true)
    public BlogImage find(Long id) {
        BlogImage image = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bilden finns inte"));
        userServiceClient.getChild(image.getChildId());
        return image;
    }

    /** Deletes the uploaded image behind a blog post. Ignores posts without an uploaded image. */
    public void deleteByUrl(String url, Long childId) {
        if (url == null || !url.matches(URL_PREFIX + "\\d{1,18}")) {
            return;
        }
        Long imageId = Long.valueOf(url.substring(URL_PREFIX.length()));
        repository.deleteByIdAndChildId(imageId, childId);
    }
}
