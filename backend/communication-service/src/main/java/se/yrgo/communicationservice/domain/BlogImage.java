package se.yrgo.communicationservice.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * An image uploaded for a blog post about a child.
 * childId is used to check who is allowed to see the image.
 */
@Entity
public class BlogImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long childId;

    @Column(nullable = false, length = 50)
    private String contentType;

    @Lob
    @Column(nullable = false, columnDefinition = "mediumblob")
    private byte[] data;

    @Column(nullable = false)
    private Long uploadedById;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected BlogImage() {}

    public BlogImage(Long childId, String contentType, byte[] data, Long uploadedById) {
        this.childId = childId;
        this.contentType = contentType;
        this.data = data;
        this.uploadedById = uploadedById;
    }

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getChildId() {
        return childId;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getData() {
        return data;
    }
}
