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
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table
public class MockExam {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String name;
    private String difficulty;
    private String targetArea;
    private Long duration;
    private Double price;
    @Column(columnDefinition = "boolean default false")
    private boolean status;
    @Column(columnDefinition = "boolean default true")
    private boolean newSubscription;
    @ManyToOne
    @JoinColumn(name = "exam_id", nullable = false)
    private SubExam subExam;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
    @OneToMany(mappedBy = "mockExam")
    private Set<MockExamQuestion> mockExamQuestions;
    @OneToMany(mappedBy = "mockExam")
    private Set<StudentMockExam> studentMockExams;
    @OneToMany(mappedBy = "mockExam")
    private Set<PaymentClasses> paymentClasses;
}
