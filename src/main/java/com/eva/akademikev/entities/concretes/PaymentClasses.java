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
@Table(name = "payment_classes")
public class PaymentClasses {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "users")
    private User users;
    @ManyToOne
    @JoinColumn(name = "payments", nullable = false)
    private Payment payments;
    @ManyToOne
    @JoinColumn(name = "classes")
    private Classes classes;
    @ManyToOne
    @JoinColumn(name = "mockExam")
    private MockExam mockExam;
    @ManyToOne
    @JoinColumn(name = "educationPackage")
    private EducationPackage educationPackage;
    private String notes;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
    @OneToMany(mappedBy = "paymentClasses")
    private Set<StudentCoupon> studentCoupons;
}
