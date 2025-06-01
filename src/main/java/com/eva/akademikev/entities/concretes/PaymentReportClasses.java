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
@Table(name = "payment_report_classes")
public class PaymentReportClasses {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    private Classes classes;

    @Column(name = "student_count")
    private Long studentCount;

    @Column(name = "remaining_slots")
    private Long remainingSlots;

    @Column(name = "teacher_earnings")
    private Double teacherEarnings;

    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;

    @Column(name = "updated_at")
    private Date updatedAt;

    @OneToMany(mappedBy = "paymentReportClasses")
    private Set<PaymentReport> paymentReports;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = new Date();
    }
}