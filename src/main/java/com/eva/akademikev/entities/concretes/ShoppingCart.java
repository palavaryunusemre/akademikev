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
@Table(name = "shopping_cart")
public class ShoppingCart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "student_id",nullable = false)
    private User users;
    @ManyToOne
    @JoinColumn(name = "class_id")
    private Classes classes;
    @ManyToOne
    @JoinColumn(name = "mockExam")
    private MockExam mockExam;
    @ManyToOne
    @JoinColumn(name = "educationPackage")
    private EducationPackage educationPackage;
    private boolean status;
    private String notes;
    private String merchantOid;
    @ManyToOne
    @JoinColumn(name = "coupon_id")
    private StudentCoupon coupons;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;

}
