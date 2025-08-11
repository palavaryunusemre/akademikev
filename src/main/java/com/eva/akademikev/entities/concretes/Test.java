package com.eva.akademikev.entities.concretes;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "test")
public class Test {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @ManyToOne
    @JoinColumn(name = "teacherLessonSubjectId",nullable = false)
    private TeacherLessonSubject teacherLessonSubjectId;

    @NotNull
    @NotBlank
    @Column(name = "title")
    @Size(max = 50)
    private String title;

    @Column(name = "description")
    private String description;

    @Column(name = "draft")
    private boolean draft;

    @OneToMany(mappedBy = "test")
    private Set<Question> questions;

    @OneToMany(mappedBy = "test")
    private Set<StudentTest> studentTests;

    @OneToMany(mappedBy = "test")
    private Set<Comment> comments;

    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;

}
