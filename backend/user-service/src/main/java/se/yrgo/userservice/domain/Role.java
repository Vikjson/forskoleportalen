//package se.yrgo.userservice.domain;
//
//import jakarta.persistence.*;
//
//@Entity
//public class Role {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false, unique = true)
//    private RoleType roleType;
//
//    public Role() {}
//
//    public Role(RoleType roleType) {
//        this.roleType = roleType;
//    }
//
//    public RoleType getRoleType() {
//        return roleType;
//    }
//
//    public enum RoleType {
//        ADMIN,
//        PARENT,
//        TEACHER
//    }
//}
