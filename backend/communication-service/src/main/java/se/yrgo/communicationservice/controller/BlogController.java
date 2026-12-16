package se.yrgo.communicationservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import se.yrgo.communicationservice.dto.BlogPostDto;
import se.yrgo.communicationservice.dto.BlogPostRequest;
import se.yrgo.communicationservice.service.BlogImageService;
import se.yrgo.communicationservice.service.BlogService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import se.yrgo.communicationservice.domain.BlogImage;
import se.yrgo.communicationservice.dto.BlogImageDto;

import java.io.IOException;

import java.util.List;

@RestController
@RequestMapping("/api/blog")
public class BlogController {

    private final BlogService service;
    private final BlogImageService imageService;

    public BlogController(BlogService service, BlogImageService imageService) {
        this.service = service;
        this.imageService = imageService;
    }


    @GetMapping("/child/{childId}")
    public List<BlogPostDto> getByChild(@PathVariable Long childId) {
        return service.findByChild(childId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public BlogPostDto create(@Valid @RequestBody BlogPostRequest request) {
        return service.create(request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/images")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public BlogImageDto uploadImage(@RequestParam Long childId,
                                    @RequestParam MultipartFile file) throws IOException {
        return imageService.upload(childId, file);
    }

    @GetMapping("/images/{id}")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        BlogImage image = imageService.find(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.getContentType()))
                .body(image.getData());
    }
}