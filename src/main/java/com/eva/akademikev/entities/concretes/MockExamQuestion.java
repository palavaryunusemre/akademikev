package com.eva.akademikev.entities.concretes;

import com.eva.akademikev.enums.CorrectOption;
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
public class MockExamQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition = "TEXT")
    private String question;
    @Column(columnDefinition = "TEXT")
    private String optionA;
    @Column(columnDefinition = "TEXT")
    private String optionB;
    @Column(columnDefinition = "TEXT")
    private String optionC;
    @Column(columnDefinition = "TEXT")
    private String optionD;
    @Column(columnDefinition = "TEXT")
    private String optionE;
    @Enumerated(EnumType.STRING)
    private CorrectOption correctOption;
    @Column(columnDefinition = "TEXT")
    private String explanation;
    private String lesson;
    private String subjects;
    @ManyToOne
    @JoinColumn(name = "mock_exam_id", nullable = false)
    private MockExam mockExam;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
    @OneToMany(mappedBy = "mockExamQuestion")
    private Set<StudentMockExamQuestion> studentMockExamQuestions;
}
