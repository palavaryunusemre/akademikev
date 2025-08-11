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
public class EducationPackageLessons {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "educationPackage")
    private EducationPackage educationPackage;
    @ManyToOne
    @JoinColumn(name="lessonExam")
    private LessonExam lessonExam;
    private Integer weeklyLessonHours;
    private Integer totalLessonHours;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
    @OneToMany(mappedBy = "educationPackageLessons")
    private Set<EducationPackageLessonTime> educationPackageLessonTimes;
    @OneToMany(mappedBy = "educationPackageLessons")
    private Set<EducationPackageLessonTeacher> educationPackageLessonTeachers;
}
