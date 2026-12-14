package se.yrgo.communicationservice.dto;

import se.yrgo.communicationservice.domain.BlogPost;

import java.time.LocalDateTime;

public record BlogPostDto(
        Long id,
        Long childId,
        String title,
        String content,
        String imageUrl,
        Long authorId,
        String authorName,
        LocalDateTime createdAt
) {
    public static BlogPostDto from(BlogPost post) {
        return new BlogPostDto(
                post.getId(),
                post.getChildId(),
                post.getTitle(),
                post.getContent(),
                post.getImageUrl(),
                post.getAuthorId(),
                post.getAuthorName(),
                post.getCreatedAt());
    }
}