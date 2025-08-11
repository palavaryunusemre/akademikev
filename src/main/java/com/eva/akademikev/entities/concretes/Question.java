package com.eva.akademikev.entities.concretes;

import com.eva.akademikev.enums.CorrectOption;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.util.Date;
import java.util.Set;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @ManyToOne
    @JoinColumn(name = "testId",nullable = false)
    private Test test;

    @Column(name = "question", columnDefinition="text")
    private String question;

    @Enumerated(EnumType.STRING)
    @Column(name = "correctOption")
    private CorrectOption correctOption;

    @Column(name = "optionA", columnDefinition="text")
    private String optionA;

    @Column(name = "optionB", columnDefinition="text")
    private String optionB;

    @Column(name = "optionC", columnDefinition="text")
    private String optionC;

    @Column(name = "optionD", columnDefinition="text")
    private String optionD;

    @Column(name = "optionE", columnDefinition="text")
    private String optionE;

    @Column(name = "index")
    private int index;

    @Column(name= "optionTypeA")
    private String typeA;

    @Column(name= "optionTypeB")
    private String typeB;

    @Column(name= "optionTypeC")
    private String typeC;

    @Column(name= "optionTypeD")
    private String typeD;

    @Column(name= "optionTypeE")
    private String typeE;

    @Column(name= "questionType")
    private String typeQuestion;

    @OneToMany(mappedBy = "question")
    private Set<StudentQuestion> studentQuestions;

    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
}
