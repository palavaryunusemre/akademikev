package com.eva.akademikev.entities.concretes;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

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
    private Double overallSuccessRate;
    private Long testCount;
    private Long mockExamCount;
    private Long questionCount;
    private Long correctAnswer;
    private Long wrongAnswer;
    private Long blankAnswer;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @CreationTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
}
