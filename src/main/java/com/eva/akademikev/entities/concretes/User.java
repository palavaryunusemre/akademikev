package com.eva.akademikev.entities.concretes;

import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.enums.UserType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Table(name="users")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name="id")
    private UUID id;

    @Column(name = "google_id")
    private String googleId;

    @Email
    @NotBlank
    @NotNull
    @Column(name="email",unique = true)
    @Size(max = 50)
    private String email;

    @NotBlank
    @NotNull
    @Size(max = 50)
    @Column(name = "first_name")
    private String firstName;

    @NotBlank
    @NotNull
    @Column(name = "last_name")
    @Size(max = 50)
    private String lastName;

    @NotBlank
    @NotNull
    @Column(name="password")
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    @NotNull
    private Roles role;

    @Column(name = "provider_type")
    private String providerType;

    @Column(name = "provider_token")
    private String providerToken;

    @Column(name = "recommend_exam_id")
    private int recommendedExamId = 1;

    @Column(name = "visible_account")
    private boolean visibleAccount = false;

    @Column(name = "picture_url", columnDefinition="text")
    private String pictureUrl;

    @Column(name = "status")
    private int status;

    @Size(max = 20)
    @Column(name = "nick_name", unique = true)
    private String nickName;

    @Column(name = "diploma", columnDefinition="text")
    private String diploma;

    @Column(name = "super_activate")
    private Boolean superActivate = false;

    @Column(name = "email_verified")
    private boolean emailVerified = false;

    @Column(name = "verification_token")
    private String verificationToken;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type")
    private UserType userType;

    private Long identityNumber;

    private String phoneNumber;

    private String address;
    private String videoUrl;
    @Size(max = 5)
    private String couponCode;

    @ManyToOne
    @JoinColumn(name = "reference",nullable = true)
    private ReferenceCode referenceCode;

    @CreationTimestamp
    @Column(updatable = false, name="created_at")
    private Date createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Date updatedAt;

    @OneToMany(mappedBy = "user")
    private Set<Comment> comments;

    @OneToMany(mappedBy = "user")
    private Set<AnswerComment> answerComments;
    @OneToMany(mappedBy = "userTeacher")
    private Set<TeacherLesson> teacherLessons;
    @OneToMany(mappedBy = "userTeacher")
    private Set<StudentTeacher> teacherStudent;
    @OneToMany(mappedBy = "userStudent")
    private Set<StudentTeacher> studentTeacher;
    @OneToMany(mappedBy = "userStudent")
    private Set<StudentTest> studentTests;
    @OneToMany(mappedBy = "teacher")
    private Set<Meeting> meetings;
    @OneToMany(mappedBy = "users")
    private Set<RePassword> rePasswords;
    @OneToMany(mappedBy = "user")
    private Set<Classes> classes;
    @OneToMany(mappedBy = "users")
    private Set<TeacherCv> teacherCvs;
    @OneToMany(mappedBy = "users")
    private Set<TeacherContract> teacherContracts;
    @OneToMany(mappedBy = "users")
    private Set<StudentNotes> studentNotes;
    @OneToMany(mappedBy = "users")
    private Set<Payment> payments;
    @OneToMany(mappedBy = "users")
    private Set<ShoppingCart> shoppingCarts;
    @OneToMany(mappedBy = "users")
    private Set<BankInformation> bankInformation;
    @OneToMany(mappedBy = "users")
    private Set<PaymentReport> paymentReports;
    @OneToMany(mappedBy = "users")
    private Set<StudentCourseRequest> studentCourseRequests;
    @OneToMany(mappedBy = "users")
    private Set<StudentMockExam> studentMockExams;
    @OneToMany(mappedBy = "users")
    private Set<StudentGeneralScores> studentGeneralScores;
    @OneToMany(mappedBy = "users")
    private Set<EducationPackageSubscription> educationPackageSubscriptions;
    @OneToMany(mappedBy = "users")
    private Set<PaymentClasses> paymentClasses;
    @OneToMany(mappedBy = "users")
    private Set<EducationPackageLessonTeacher> educationPackageLessonTeachers;
    @OneToMany(mappedBy = "users")
    private Set<StudentCustomTest> studentCustomTests;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }
}
