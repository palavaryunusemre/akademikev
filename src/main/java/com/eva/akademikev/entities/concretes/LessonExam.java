package com.eva.akademikev.entities.concretes;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.Set;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name="lesson_exam")
public class LessonExam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;

    @ManyToOne
    @JoinColumn(name = "sub_examId",nullable = false)
    private SubExam subExam;

    @ManyToOne
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @OneToMany(mappedBy = "lessonExam")
    private Set<TeacherLesson> teacherLessons;
    @OneToMany(mappedBy = "lessonExam")
    private Set<EducationPackageLessons> educationPackageLessons;
    @OneToMany(mappedBy = "lessonExam")
    private Set<QuestionPool> questionPools;
    @OneToMany(mappedBy = "lessonExam")
    private Set<StudentCustomTest> studentCustomTests;

}
