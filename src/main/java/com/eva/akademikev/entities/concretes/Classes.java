package com.eva.akademikev.entities.concretes;

import com.eva.akademikev.enums.ClassType;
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
@Table(name = "classes")
public class Classes {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;
    @Column(name = "class_name")
    private String className;
    @ManyToOne()
    @JoinColumn(name = "teacher_id", nullable = false)
    private User user;
    @ManyToOne
    @JoinColumn(name = "sub_exam_id", nullable = false)
    private SubExam subExam;
    @Enumerated(EnumType.STRING)
    @Column(name = "class_type")
    private ClassType classType;
    private int quota;
    @Column(columnDefinition = "boolean default true")
    private boolean newSubscriptions = true;
    @Column(columnDefinition = "boolean default false")
    private boolean paymentReport = false;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
    @OneToMany(mappedBy = "classes")
    private Set<TeacherClassTimes> teacherClassTimes;
    @OneToMany(mappedBy = "classes")
    private Set<Subscription> subscriptions;
    @OneToMany(mappedBy = "classes")
    private Set<PaymentClasses> paymentClasses;
    @OneToMany(mappedBy = "classes")
    private Set<StudentNotes> studentNotes;
    @OneToMany(mappedBy = "classes")
    private Set<ShoppingCart> shoppingCarts;
    @OneToMany(mappedBy = "classes")
    private Set<PaymentReportClasses> paymentReportClasses;
}
