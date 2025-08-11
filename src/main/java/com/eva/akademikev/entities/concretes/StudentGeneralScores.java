package com.eva.akademikev.entities.concretes;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table
public class StudentGeneralScores {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "student", nullable = false)
    private User users;
    @Builder.Default
    private double overallSuccessRate = 0.0;
    @Builder.Default
    private long testCount = 0L;
    @Builder.Default
    private long mockExamCount = 0L;
    @Builder.Default
    private long questionCount = 0L;
    @Builder.Default
    private long correctAnswer = 0L;
    @Builder.Default
    private long wrongAnswer = 0L;
    @Builder.Default
    private long blankAnswer = 0L;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
}
