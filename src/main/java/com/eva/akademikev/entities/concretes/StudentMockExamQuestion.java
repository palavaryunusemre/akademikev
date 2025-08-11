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

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table
public class StudentMockExamQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(name = "correct_option",nullable = true)
    private CorrectOption correctOption;
    @ManyToOne
    @JoinColumn(name = "studentMockExam", nullable = false)
    private StudentMockExam studentMockExam;
    @ManyToOne
    @JoinColumn(name = "mockExamQuestion", nullable = false)
    private MockExamQuestion mockExamQuestion;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;

}
