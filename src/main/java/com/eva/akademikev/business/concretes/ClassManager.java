package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.ClassService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.services.abstracts.EmailService;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.request.MeetingDateUpdateRequest;
import com.eva.akademikev.types.request.TeacherClassRequest;
import com.eva.akademikev.types.request.UpdateClassNameRequest;
import com.eva.akademikev.types.request.UpdateLessonTimeRequest;
import com.eva.akademikev.utilities.components.Mask;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.eva.akademikev.config.CacheConstants.SEARCH_TEACHER;
import static com.eva.akademikev.config.CacheConstants.TEACHERS;

@Service
@RequiredArgsConstructor
public class ClassManager implements ClassService {
    private final ClassesDao classesDao;
    private final TeacherClassTimeDao teacherClassTimeDao;
    private final SubscriptionTypeDao subscriptionTypeDao;
    private final CurrentUserService currentUserService;
    private final StudentTeacherDao studentTeacherDao;
    private final EmailService emailService;
    private final SubscriptionDao subscriptionDao;
    private final Mask mask;
    private final BankInformationDao bankInformationDao;
    private final UserDao userDao;
    private final PaymentReportDao paymentReportDao;
    private final PaymentReportClassesDao paymentReportClassesDao;
    private final TeacherLessonDao teacherLessonDao;
    private final MeetingDao meetingDao;
    @Override
    public DataResult<List<TeacherClassOutput>> getTeacherClasses(TeacherClassRequest request) {
        List<TeacherClassOutput> responses = classesDao.getTeacherClasses(request.getTeacherId(), currentUserService.getCurrentUserId());
        responses = responses.stream()
                .distinct()
                .map(index -> {
                    SubscriptionType subscriptionType = subscriptionTypeDao.findByClassType(index.classType()).get();
                    double discount = 0;
                    String discountText = "";
                    double discountPrice = 0;
                    double price = teacherClassTimeDao.findAllByClassesId(index.classId()).size() * subscriptionType.getPrice();
                    if (subscriptionType.getDiscounts() != null) {
                        discount = subscriptionType.getDiscounts().getProportion();
                        discountText = subscriptionType.getDiscounts().getText();
                        discountPrice = price - (price * subscriptionType.getDiscounts().getProportion() / 100);
                    }
                    return new TeacherClassOutput(
                            index.classId(),
                            index.className(),
                            index.subExamName(),
                            index.lessonName(),
                            index.classType(),
                            index.count(),
                            price,
                            discount,
                            discountPrice,
                            discountText
                    );
                })
                .collect(Collectors.toList());
        return new DataResult<>(responses, true, 200);
    }
    @Override
    public DataResult<List<TeacherClassTimeOutput>> getTeacherClassTimes(Integer id) {
        List<TeacherClassTimeOutput> response = teacherClassTimeDao.teacherClassTimes(id);
        if (response.isEmpty())
            return new DataResult<>(false, 5005, "Geçersiz sınıf seçimi.");

        return new DataResult<>(response, true, 200);
    }
    @Override
    public DataResult<List<TeacherEarningsReportOutput>> getTeacherPaymentReport() {
        List<ClassWithTeacherOutput> allClasses = classesDao.findAllClassesWithTeacherInfo();
        final AtomicReference<DataResult<List<TeacherEarningsReportOutput>>> errorResult = new AtomicReference<>();
        // Sınıfların kazançlarını hesapla
        List<ClassWithTeacherOutput> classesWithEarnings = calculatePayment(filteredClasses(allClasses), errorResult);
        if (errorResult.get() != null) {
            return errorResult.get();
        }
        return new DataResult<>(teacherReport(classesWithEarnings), true, 200);
    }
    @CacheEvict(value = {TEACHERS, SEARCH_TEACHER}, allEntries = true)
    @Transactional
    @Override
    public Result<String> updateLessonTimes(UpdateLessonTimeRequest request) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAfter = request.getDate().plusHours(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy 'Saat' HH:mm", new Locale("tr", "TR"));
        if (request.getDate().isBefore(now)) {
            return new Result<>(false, 5005, "Geçmiş tarihli ders tanımlanamaz");
        }
        if (!teacherClassTimeDao.control(request.getTeacherId(), request.getDate(), oneHourAfter, request.getTimeId()).isEmpty()) {
            return new Result<>(false, 5005,
                    request.getDate().format(formatter) + " tarihi için mevcut bir dersiniz var. Lütfen farklı bir tarih ile kayıt oluşturunuz. Seçtiğiniz ders tarihin de aktif olarak ders işlenecek bir sınıf olabilir.");
        }
        TeacherClassTimes teacherClassTimes = teacherClassTimeDao.findById(request.getTimeId());
        LocalDateTime oldDate = teacherClassTimes.getDate();
        teacherClassTimes.setDate(request.getDate());
        teacherClassTimeDao.save(teacherClassTimes);
        List<Subscription> subscriptions = subscriptionDao.findByClassesId(teacherClassTimes.getClasses().getId());
        // Sınıfın son ders tarihi
        LocalDateTime lastClassDate = teacherClassTimeDao.findTopByClassesIdOrderByDateDesc(teacherClassTimes.getClasses().getId())
                .map(TeacherClassTimes::getDate)
                .orElse(LocalDateTime.now());
        // Sınıfın ilk ders tarihi
        LocalDateTime firstClassDate = teacherClassTimeDao.findTopByClassesIdOrderByDateAsc(teacherClassTimes.getClasses().getId())
                .map(TeacherClassTimes::getDate)
                .orElse(LocalDateTime.now());
        // Abonelik tarhilerinin güncellenmesi
        for (Subscription subscription : subscriptions) {
            LocalDateTime startDate = firstClassDate.minusDays(1);
            subscription.setStartDate(startDate);
            LocalDateTime endDate = lastClassDate.plusDays(3);
            subscription.setEndDate(endDate);
            subscription.setStatus(true);
            subscriptionDao.save(subscription);
        }
        Optional<Meeting> meeting = meetingDao.findByTeacherClassTimesId(request.getTimeId());
        if(meeting.isPresent()){
            meeting.get().setDuration(0L);
            meetingDao.save(meeting.get());
        }
        // Öğretmen bildirimi
        MeetingDateUpdateRequest meetingDateUpdateTeacherRequest = MeetingDateUpdateRequest.builder()
                .className(teacherClassTimes.getClasses().getClassName())
                .oldDate(oldDate)
                .newDate(request.getDate())
                .email(teacherClassTimes.getClasses().getUser().getEmail())
                .userName(teacherClassTimes.getClasses().getUser().getFirstName() + " " + teacherClassTimes.getClasses().getUser().getLastName())
                .build();
        emailService.sendLessonTimeUpdate(meetingDateUpdateTeacherRequest);
        // Öğrenci bildirimi
        List<StudentTeacher> students = studentTeacherDao.findBySubscriptionClassesIdAndSubscriptionStatus(teacherClassTimes.getClasses().getId(), true);
        for (StudentTeacher student : students) {
            MeetingDateUpdateRequest meetingDateUpdateRequest = MeetingDateUpdateRequest.builder()
                    .className(teacherClassTimes.getClasses().getClassName())
                    .oldDate(oldDate)
                    .newDate(request.getDate())
                    .email(student.getUserStudent().getEmail())
                    .userName(student.getUserStudent().getFirstName() + " " + student.getUserStudent().getLastName())
                    .build();
            emailService.sendLessonTimeUpdate(meetingDateUpdateRequest);
        }
        return new Result<>(true, 200);
    }
    @Override
    public DataResult<List<TeacherClassOutput>> getTeacherClassesUpdate(UUID teacherId) {
        LocalDateTime thresholdDate = LocalDateTime.now().minusDays(3);
        boolean isAdmin = Roles.ADMIN.toString().equals(currentUserService.getCurrentUserRole());
        List<TeacherClassOutput> result = teacherClassTimeDao.teacherClassTimesUpdate(teacherId, thresholdDate, isAdmin);
        return new DataResult<>(result, true, 200);
    }
    @Override
    public DataResult<List<TeacherClassTimeOutput>> getClassTimesUpdate(int id) {
        Classes classes = classesDao.getById(id);
        if (classes == null)
            return new DataResult<>(false, 5005, "Geçersiz sınıf.");
        boolean isAdmin = Roles.ADMIN.toString().equals(currentUserService.getCurrentUserRole());

        return new DataResult<>(teacherClassTimeDao.findByClassTimesUpdate(id, isAdmin), true, 200);
    }
    @Override
    public Result<String> updateClassName(UpdateClassNameRequest request) {
        Optional<Classes> classes = classesDao.findById(request.getId());
        if (classes.isEmpty())
            return new Result<>(false, 5005, "Sınıf bulunamadı.");
        if (!classes.get().getUser().getId().equals(currentUserService.getCurrentUserId()))
            return new Result<>(false, 5005, "Sınıf bulunamadı.");
        if (!classesDao.findAllByIdAndClassNameAndUserId(request.getId(), request.getName().trim(), currentUserService.getCurrentUserId()).isEmpty())
            return new Result<>(false, 5005, String.format("%s ismine sahip bir sınıfa sahipsiniz.", request.getName().trim()));
        classes.get().setClassName(request.getName().trim());
        classesDao.save(classes.get());
        return new Result<>(true, 200, "Sınıf ismi değiştirildi.");
    }
    @Override
    public DataResult<List<ClassesCountOutput>> getClassCount() {
        List<TeacherClassTimes> expiredLastClassTimes = teacherClassTimeDao.findClassesWithLastLessonMoreThan3DaysAgo(LocalDateTime.now().minusDays(3));
        List<ClassesCountOutput> responses = expiredLastClassTimes.stream().map(index -> {
            Lesson lesson = teacherLessonDao.findFirstByUserTeacherId(index.getClasses().getUser().getId()).get().getLessonExam().getLesson();
            return new ClassesCountOutput(
                    index.getId(),
                    index.getClasses().getClassType(),
                    List.of(Date.from(index.getDate().atZone(ZoneId.systemDefault()).toInstant())),
                    lesson.getId(),
                    lesson.getName(),
                    index.getClasses().getSubExam().getExam().getId(),
                    index.getClasses().getSubExam().getExam().getName()
            );
        }).collect(Collectors.toList());
        return new DataResult<>(responses, true, 200);
    }
    private List<ClassWithTeacherOutput> filteredClasses(List<ClassWithTeacherOutput> allClasses) {
        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        return allClasses.stream()
                .filter(c -> {
                    // Sınıfın son ders tarihini bul
                    Optional<TeacherClassTimes> lastClassTime = teacherClassTimeDao
                            .findTopByClassesIdOrderByDateDesc(c.classId());

                    if (lastClassTime.isPresent()) {
                        // Son ders tarihinden 3 gün geçmiş mi kontrol et
                        return lastClassTime.get().getDate().isBefore(threeDaysAgo);
                    }
                    return true; // Eğer ders zamanı bulunamazsa, sınıfı dahil et
                })
                .collect(Collectors.toList());
    }
    private List<ClassWithTeacherOutput> calculatePayment(List<ClassWithTeacherOutput> filteredClasses, AtomicReference<DataResult<List<TeacherEarningsReportOutput>>> errorResult) {
        return filteredClasses.stream()
                .map(c -> {
                    SubscriptionType subscriptionType = subscriptionTypeDao
                            .findByClassType(c.classType()).get();
                    if (subscriptionType == null) {
                        errorResult.set(new DataResult<>(false, 5005, "Subscription type not found"));
                        return null;
                    }
                    // Aboneliklerden gelen indirim oranlarını hesaba kat
                    double totalEarning = 0.0;
                    List<Subscription> subscriptions = subscriptionDao.findByClassesId(c.classId());
                    for (Subscription subscription : subscriptions) {
                        double discountRate = (subscription.getDiscountProportion() != null) ?
                                subscription.getDiscountProportion() : 0.0;
                        // Fiyatı hesapla: Abonelik fiyatı * (1 - indirim oranı) * 0.55 (öğretmen payı)
                        double subscriptionEarning = subscriptionType.getPrice() *
                                (1 - discountRate / 100) * 0.55;
                        totalEarning += subscriptionEarning;
                    }
                    totalEarning = Math.ceil(totalEarning);

                    return new ClassWithTeacherOutput(
                            c.classId(),
                            c.className(),
                            c.classType(),
                            c.quota(),
                            c.studentCount(),
                            c.remainingSlots(),
                            c.subExamName(),
                            totalEarning,
                            c.teacherId(),
                            c.teacherName(),
                            c.teacherEmail(),
                            c.teacherIdentityNumber()
                    );
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
    private List<TeacherEarningsReportOutput> teacherReport(List<ClassWithTeacherOutput> classesWithEarnings) {
        Map<UUID, List<ClassWithTeacherOutput>> classesByTeacher = classesWithEarnings.stream()
                .collect(Collectors.groupingBy(ClassWithTeacherOutput::teacherId));
        return classesByTeacher.entrySet().stream()
                .map(entry -> {
                    UUID teacherId = entry.getKey();
                    List<ClassWithTeacherOutput> teacherClasses = entry.getValue();

                    // İlk sınıftan öğretmen bilgilerini al
                    ClassWithTeacherOutput firstClass = teacherClasses.get(0);
                    String teacherName = firstClass.teacherName();
                    String teacherEmail = firstClass.teacherEmail();
                    Long teacherIdentityNumber = firstClass.teacherIdentityNumber();
                    String iban = bankInformationDao.findByUsersId(teacherId).isPresent() ? bankInformationDao.findByUsersId(teacherId).get().getIban() : null;

                    // Öğretmen kullanıcısını bul
                    User teacher = userDao.findById(teacherId)
                            .orElseThrow(() -> new RuntimeException("Öğretmen bulunamadı: " + teacherId));

                    // ClassWithTeacherOutput'tan ClassStudentCountOutput'a dönüştür
                    List<ClassStudentCountOutput> classOutputs = teacherClasses.stream()
                            .map(c -> new ClassStudentCountOutput(
                                    c.classId(),
                                    c.className(),
                                    c.classType(),
                                    c.quota(),
                                    c.studentCount(),
                                    c.remainingSlots(),
                                    c.subExamName(),
                                    c.teacherEarnings()
                            ))
                            .collect(Collectors.toList());

                    // Abonelik tipi ve sınıf tipini birleştirerek gruplandır
                    Map<String, Double> combinedEarnings = new LinkedHashMap<>();

                    // Tüm olası kombinasyonları sıfır değeri ile başlat
                    for (ClassType classType : ClassType.values()) {
                        combinedEarnings.put(classType.toString(), 0.0);
                    }

                    // Gerçek değerleri hesapla
                    teacherClasses.forEach(c -> {
                        combinedEarnings.put(c.classType().toString(),
                                combinedEarnings.getOrDefault(c.classType().toString(), 0.0) + c.teacherEarnings());
                    });

                    // Toplam kazanç
                    Double totalEarnings = teacherClasses.stream()
                            .mapToDouble(ClassWithTeacherOutput::teacherEarnings)
                            .sum();

                    // Bireysel ve toplu sınıf sayılarını hesapla
                    int individualClassCount = (int) teacherClasses.stream()
                            .filter(c -> c.classType() == ClassType.INDIVIDUAL)
                            .count();

                    int groupClassCount = (int) teacherClasses.stream()
                            .filter(c -> c.classType() == ClassType.GROUP)
                            .count();

                    int totalClassCount = teacherClasses.size();

                    // Öğrenci bilgilerini maskeleyerek getir
                    List<StudentDiscountInfoOutput> students = new ArrayList<>();

                    // Tüm sınıfları dolaş
                    for (ClassWithTeacherOutput classOutput : teacherClasses) {
                        List<Subscription> subscriptions = subscriptionDao.findByClassesId(classOutput.classId());

                        Classes classEntity = classesDao.findById(classOutput.classId())
                                .orElseThrow(() -> new RuntimeException("Sınıf bulunamadı: " + classOutput.classId()));

                        if (!classEntity.isPaymentReport()) {
                            PaymentReportClasses paymentReportClass = PaymentReportClasses.builder()
                                    .classes(classEntity)
                                    .studentCount(classOutput.studentCount())
                                    .remainingSlots(classOutput.remainingSlots())
                                    .teacherEarnings(classOutput.teacherEarnings())
                                    .build();

                            PaymentReportClasses savedPaymentReportClass = paymentReportClassesDao.save(paymentReportClass);

                            // Öğretmen için PaymentReport oluştur
                            PaymentReport paymentReport = PaymentReport.builder()
                                    .users(teacher)
                                    .paymentReportClasses(savedPaymentReportClass)
                                    .totalEarnings(totalEarnings)
                                    .individualClassCount(individualClassCount)
                                    .groupClassCount(groupClassCount)
                                    .totalClassCount(totalClassCount)
                                    .build();

                            paymentReportDao.save(paymentReport);

                            // Sınıfın ödeme raporunu oluşturuldu olarak işaretle
                            classEntity.setPaymentReport(true);
                            classesDao.save(classEntity);
                        }

                        // Her abonelik için öğrencileri getir
                        for (Subscription subscription : subscriptions) {
                            StudentTeacher studentTeacher = studentTeacherDao.findBySubscriptionId(subscription.getId());
                            User student = studentTeacher.getUserStudent();
                            // İsmi maskele
                            String maskedName = mask.maskStudentName(student.getFirstName(), student.getLastName());

                            // İndirim oranını al
                            Double discountProportion = subscription.getDiscountProportion() != null ?
                                    subscription.getDiscountProportion() : 0.0;

                            students.add(new StudentDiscountInfoOutput(
                                    maskedName,
                                    classOutput.className(),
                                    discountProportion
                            ));
                        }
                    }

                    return new TeacherEarningsReportOutput(
                            teacherId,
                            teacherName,
                            teacherEmail,
                            teacherIdentityNumber,
                            iban,
                            classOutputs,
                            combinedEarnings,
                            totalEarnings,
                            individualClassCount,
                            groupClassCount,
                            totalClassCount,
                            students
                    );
                })
                .collect(Collectors.toList());
    }
}