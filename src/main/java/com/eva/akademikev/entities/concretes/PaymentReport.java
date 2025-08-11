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
@Table(name = "payment_report")
public class PaymentReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "users", nullable = false)
    private User users;

    @ManyToOne
    @JoinColumn(name = "payment_class_id", nullable = false)
    private PaymentReportClasses paymentReportClasses;

    @Column(name = "total_earnings")
    private Double totalEarnings;

    @Column(name = "individual_class_count")
    private Integer individualClassCount;

    @Column(name = "group_class_count")
    private Integer groupClassCount;

    @Column(name = "total_class_count")
    private Integer totalClassCount;

    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;

}