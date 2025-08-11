    package com.eva.akademikev.entities.concretes;

    import jakarta.persistence.*;
    import jakarta.validation.constraints.NotBlank;
    import jakarta.validation.constraints.NotNull;
    import lombok.AllArgsConstructor;
    import lombok.Builder;
    import lombok.Data;
    import lombok.NoArgsConstructor;
    import org.hibernate.annotations.CreationTimestamp;
    import org.hibernate.annotations.UpdateTimestamp;

    import java.time.LocalDateTime;
    import java.util.ArrayList;
    import java.util.Date;
    import java.util.List;

    @Entity
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Table(name="meetings")
    public class Meeting {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @NotNull
        @NotBlank
        @Column(name = "meeting_id")
        private String meetingId;

        @NotNull
        @NotBlank
        @Column
        private String meetingName;

        @NotNull
        @NotBlank
        @Column
        private String moderatorPassword;

        @NotNull
        @NotBlank
        @Column
        private String attendeePassword;

        @Column
        private LocalDateTime startTime;

        @Column
        private LocalDateTime endTime;

        @Column
        private boolean isActive = true;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "teacher_id", nullable = false)
        private User teacher;

        @Column
        private Boolean isRecordable;

        @Column
        private String welcomeMessage;

        private String endReason;  // Toplantının sonlanma nedeni

        @ElementCollection
        private List<String> participants = new ArrayList<>();  // Katılımcı listesi

        private Integer participantCount;  // Toplantıdaki katılımcı sayısı

        private Long duration;  // Toplantı süresi (dakika)

        @ManyToOne
        @JoinColumn(name = "teacher_class_times")
        private TeacherClassTimes teacherClassTimes;

        @ManyToOne
        @JoinColumn(name = "educationPackageLessonTime")
        private EducationPackageLessonTime educationPackageLessonTime;

        @CreationTimestamp
        @Column(updatable = false)
        private Date createdAt;

        @UpdateTimestamp
        @Column()
        private Date updatedAt;
    }
