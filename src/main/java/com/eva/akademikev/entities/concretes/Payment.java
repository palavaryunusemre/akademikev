package com.eva.akademikev.entities.concretes;

import com.eva.akademikev.enums.PaymentStatus;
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
@Table(name = "payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String merchantOid;
    private double amount;
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
    @ManyToOne()
    @JoinColumn(name = "student_id", nullable = false)
    private User users;
    @CreationTimestamp
    @Column(updatable = false)
    private Date createdAt;
    @UpdateTimestamp
    @Column()
    private Date updatedAt;
    @OneToMany(mappedBy = "payments")
    private Set<PaymentClasses> paymentClasses;

}
