package com.eva.akademikev.entities.concretes;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.Set;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table
public class StudentCustomTest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String testName;
    @ManyToOne
    @JoinColumn(name = "student_id",nullable = false)
    private User users;
    private Integer questionCount;
    private Integer correctAnswerCount;
    private Integer wrongAnswerCount;
    private Integer blankAnswerCount;
    @Column(columnDefinition = "boolean default false")
    private boolean status; // Test çözüldü - çözülmedi
    @ManyToOne
    @JoinColumn(name="lessonExam")
    private LessonExam lessonExam;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
    @OneToMany(mappedBy = "studentCustomTest")
    private Set<StudentCustomTestQuestion> studentCustomTestQuestions;
}
