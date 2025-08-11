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
public class StudentMockExam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition = "boolean default false")
    private boolean status;
    @ManyToOne
    @JoinColumn(name = "mock_exam_id", nullable = false)
    private MockExam mockExam;
    @ManyToOne
    @JoinColumn(name = "student", nullable = false)
    private User users;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
    @OneToMany(mappedBy = "studentMockExam")
    private Set<StudentMockExamQuestion> studentMockExamQuestions;
    @OneToMany(mappedBy = "studentMockExam")
    private Set<StudentMockExamScores> studentMockExamScores;
}
