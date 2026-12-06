package com.expensetracker.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="users")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=254) private String email;
 @Column(name="password_hash",nullable=false,length=100) private String passwordHash;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 protected AppUser() {}
 public AppUser(String email,String passwordHash){this.email=email;this.passwordHash=passwordHash;}
 @PrePersist public void beforeInsert(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public String getEmail(){return email;} public String getPasswordHash(){return passwordHash;}
}