package com.eva.akademikev.entities.concretes;

import com.eva.akademikev.enums.CorrectOption;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "student_question")
public class StudentQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @NotNull
    @Column(name = "answer")
    @Enumerated(EnumType.STRING)
    private CorrectOption answer;

    @ManyToOne
    @JoinColumn(name = "test_id",nullable = false)
    private StudentTest studentTest;

    @ManyToOne
    @JoinColumn(name = "question_id",nullable = false)
    private Question question;

    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
}
