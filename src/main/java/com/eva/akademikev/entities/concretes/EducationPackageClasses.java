package com.eva.akademikev.entities.concretes;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.util.Date;
import java.util.Set;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table
public class EducationPackageClasses {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Integer quota;
    private Integer lessonTime;
    @ManyToOne
    @JoinColumn(name = "educationPackage")
    private EducationPackage educationPackage;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @CreationTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
    @OneToMany(mappedBy = "educationPackageClasses")
    private Set<EducationPackageLessonTime> educationPackageLessonTimes;
    @OneToMany(mappedBy = "educationPackageClasses")
    private Set<EducationPackageLessonTeacher> educationPackageLessonTeachers;
    @OneToMany(mappedBy = "educationPackageClasses")
    private Set<EducationPackageSubscription> educationPackageSubscriptions;
}
