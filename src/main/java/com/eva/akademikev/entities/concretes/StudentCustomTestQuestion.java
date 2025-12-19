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
public class StudentCustomTestQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "studentCustomTest",nullable = false)
    private StudentCustomTest studentCustomTest;
    @ManyToOne
    @JoinColumn(name = "questionPool",nullable = false)
    private QuestionPool questionPool;
    @Enumerated(EnumType.STRING)
    @Column(name = "correct_option",nullable = true)
    private CorrectOption answer;
    @Column(columnDefinition = "boolean default true")
    private boolean status; // Sorunun doğru cevaplanıp cevaplanmadığını belirtir.
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
}
