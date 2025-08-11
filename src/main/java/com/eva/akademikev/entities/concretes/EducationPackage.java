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
public class EducationPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String packageName;
    @Column(name = "description", columnDefinition="text")
    private String description;
    private Double price;
    private Double discountPrice;
    private Integer quota;
    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;
    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;
    @OneToMany(mappedBy = "educationPackage")
    private Set<EducationPackageSubscription> educationPackageSubscriptions;
    @OneToMany(mappedBy = "educationPackage")
    private Set<ShoppingCart> shoppingCarts;
    @OneToMany(mappedBy = "educationPackage")
    private Set<PaymentClasses> paymentClasses;
    @OneToMany(mappedBy = "educationPackage")
    private Set<EducationPackageLessons> educationPackageLessons;
    @OneToMany(mappedBy = "educationPackage")
    private Set<EducationPackageClasses> educationPackageClasses;

}
