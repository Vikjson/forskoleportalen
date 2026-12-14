package se.yrgo.communicationservice.domain;

import jakarta.persistence.*;


@Entity
public class GroupMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "group_id")
    private ParentGroup group;

    @Column(nullable = false)
    private Long userId;

    private String userName;

    public Long getId() {
        return id;
    }


    public ParentGroup getGroup() {
        return group;
    }

    public void setGroup(ParentGroup group) {
        this.group = group;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
