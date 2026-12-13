package se.yrgo.userservice.domain;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class SchoolGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String className;
    private String description;

    @ManyToMany
    @JoinTable(
            name = "teachers_groups",
            joinColumns = @JoinColumn(name = "schoolgroup_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> teachers = new HashSet<>();

    @OneToMany(mappedBy = "enrolledClass")
    private Set<Child> childrenInClass = new HashSet<>();

    public SchoolGroup() {
    }

    public SchoolGroup(String className, String description) {
        this.className = className;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getClassName() {
        return className;
    }

    public String getDescription() {
        return description;
    }

    public Set<User> getTeachers() {
        return teachers;
    }

    public Set<Child> getChildrenInClass() {
        return childrenInClass;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
