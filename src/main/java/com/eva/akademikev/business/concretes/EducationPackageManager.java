package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.EducationPackageService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.*;
import com.eva.akademikev.enums.ProductStatusEnum;
import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.services.abstracts.EmailService;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.input.EducationPackageLessonTimeInput;
import com.eva.akademikev.types.dtos.output.*;
import com.eva.akademikev.types.request.*;
import com.eva.akademikev.types.dtos.input.EducationPackageLessonInputs;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EducationPackageManager implements EducationPackageService {
    private final EducationPackageDao educationPackageDao;
    private final CurrentUserService currentUserService;
    private final EducationPackageSubscriptionDao educationPackageSubscriptionDao;
    private final ShoppingCartDao shoppingCartDao;
    private final EducationPackageLessonsDao educationPackageLessonsDao;
    private final LessonExamDao lessonExamDao;
    private final EducationPackageClassesDao educationPackageClassesDao;
    private final EducationPackageLessonTimeDao educationPackageLessonTimeDao;
    private final UserDao userDao;
    private final EducationPackageLessonTeacherDao educationPackageLessonTeacherDao;
    private final TeacherLessonDao teacherLessonDao;
    private final EmailService emailService;
    @Override
    public Result<String> create(CreateEducationPackageRequest request) {
        Optional<EducationPackage> educationPackage = educationPackageDao.findByPackageName(request.getPackageName());
        if(educationPackage.isPresent())
            return new Result<>(false,5005,"Aynı isme sahip eğitim paketi mevcut!");
        EducationPackage entity = EducationPackage.builder()
                .packageName(request.getPackageName())
                .description(request.getDescription())
                .price(request.getPrice())
                .quota(request.getQuota())
                .discountPrice(request.getDiscountPrice())
                .build();
        educationPackageDao.save(entity);
        return new Result<>(true,200,"Eğitim paketi başarılı bir şekilde oluşturuldu.");
    }
    @Transactional
    @Override
    public Result<String> update(EducationPackageRequest request) {
        Optional<EducationPackage> educationPackage = educationPackageDao.findById(request.getId());
        if(educationPackage.isEmpty())
            return new Result<>(false,5005,"Geçersiz eğitim paketi!");
        if(educationPackageDao.existsByPackageNameAndIdNot(request.getPackageName(),request.getId()))
            return new Result<>(false,5005,"Bu isime sahip bir eğitim paketi mevcut!");
        educationPackage.get().setPackageName(request.getPackageName());
        educationPackage.get().setDescription(request.getDescription());
        educationPackage.get().setPrice(request.getPrice());
        educationPackage.get().setQuota(request.getQuota());
        educationPackage.get().setDiscountPrice(request.getDiscountPrice());
        educationPackageDao.save(educationPackage.get());
        return new Result<>(true,200,"Eğitim paketi güncellendi.");
    }
    @Override
    public DataResult<List<EducationPackageOutput>> get() {
        List<EducationPackage> educationPackages = educationPackageDao.findAll();
        if (educationPackages.isEmpty()) {
            return new DataResult<>(null, true, 200);
        }

        boolean isAuthenticated = !currentUserService.getToken().isEmpty() && !currentUserService.getToken().isBlank();
        String userRole = isAuthenticated ? currentUserService.getCurrentUserRole() : null;
        UUID userId = isAuthenticated ? currentUserService.getCurrentUserId() : null;

        List<EducationPackageOutput> educationPackageOutputs = educationPackages.stream()
                .filter(educationPackage -> applyFilter(educationPackage, userRole, isAuthenticated, userId))
                .map(educationPackage -> mapToOutput(educationPackage, userRole, userId))
                .collect(Collectors.toList());

        return new DataResult<>(educationPackageOutputs, !educationPackageOutputs.isEmpty(), 200);
    }
    @Override
    public Result<String> createAddEducationPackageLesson(EducationPackageLessonInputs inputs) {
        try {
            EducationPackage educationPackage = educationPackageDao.findById(inputs.getEducationPackageId())
                    .orElseThrow(() -> new IllegalArgumentException("Geçersiz eğitim paketi! ID: " + inputs.getEducationPackageId()));


            Set<Integer> uniqueLessonExamIds = new HashSet<>();
            for (EducationPackageLessonRequest request : inputs.getEducationPackageLessonRequests()) {
                if (!uniqueLessonExamIds.add(request.getLessonExamId())) {
                    Optional<LessonExam> message = lessonExamDao.findById(request.getLessonExamId());
                    return new Result<>(false, 5005, String.format("Tekrarlayan ders bulundu! Tekrarlanan ders: %s", message.isPresent() ?  message.get().getLesson().getName() : request.getLessonExamId()));
                }
                Optional<EducationPackageLessons> educationPackageLessons = educationPackageLessonsDao.findByEducationPackageIdAndLessonExamId(inputs.getEducationPackageId(),request.getLessonExamId());
                if(educationPackageLessons.isPresent()){
                    return new Result<>(false,5005,String.format("%s için %s dersi daha önce tanımlanmıştır!",
                            educationPackageLessons.get().getEducationPackage().getPackageName(),educationPackageLessons.get().getLessonExam().getLesson().getName()));
                }
            }

            List<EducationPackageLessons> data = inputs.getEducationPackageLessonRequests().stream()
                    .map(input -> {
                        LessonExam lessonExam = lessonExamDao.findById(input.getLessonExamId())
                                .orElseThrow(() -> new IllegalArgumentException("Geçersiz ders! ID: " + input.getLessonExamId()));

                        return EducationPackageLessons.builder()
                                .educationPackage(educationPackage)
                                .lessonExam(lessonExam)
                                .weeklyLessonHours(input.getWeeklyLessonHours())
                                .totalLessonHours(input.getTotalLessonHours())
                                .build();
                    })
                    .collect(Collectors.toList());

            educationPackageLessonsDao.saveAll(data);
            return new Result<>(true, 200,"Eğitim paketine seçilen ders(ler) başarıyla eklendi.");
        } catch (IllegalArgumentException e) {
            return new Result<>(false, 5005, e.getMessage());
        }
    }
    @Override
    public DataResult<List<EducationPackageLessonOutput>> getEducationPackageLesson(Long id) {
        List<EducationPackageLessons> educationPackageLessons = educationPackageLessonsDao.findByEducationPackageId(id);
        if(educationPackageLessons.isEmpty())
            return new DataResult<>(null,true,200);
        List<EducationPackageLessonOutput> outputs = educationPackageLessons.stream().map(
                output-> new EducationPackageLessonOutput(
                        output.getId(),
                        output.getLessonExam().getId(),
                        output.getLessonExam().getLesson().getName(),
                        output.getWeeklyLessonHours(),
                        output.getTotalLessonHours()
                )
        ).collect(Collectors.toList());
        return new DataResult<>(outputs,true,200);
    }
    @Transactional
    @Override
    public Result<String> updateEducationPackageLesson(UpdateEducationPackageLessonRequest request) {
        Optional<EducationPackageLessons> educationPackageLessons = educationPackageLessonsDao.findById(request.getId());
        if(educationPackageLessons.isEmpty())
            return new Result<>(false,5005,"Geçersiz veri!");
        Optional<LessonExam> lessonExam = lessonExamDao.findById(request.getLessonExamId());
        if(lessonExam.isEmpty())
            return new Result<>(false,5005,"Geçersiz ders!");
        List<EducationPackageLessons> control = educationPackageLessonsDao.findAllByIdNotAndEducationPackageIdAndLessonExamId(
                request.getId(),educationPackageLessons.get().getEducationPackage().getId(),request.getLessonExamId());
        if(!control.isEmpty())
            return new Result<>(false,5005,String.format("%s paketi için %s dersine ait veri vardır!",
                    educationPackageLessons.get().getEducationPackage().getPackageName(),lessonExam.get().getLesson().getName()));
        educationPackageLessons.get().setTotalLessonHours(request.getTotalLessonHours());
        educationPackageLessons.get().setWeeklyLessonHours(request.getWeeklyLessonHours());
        educationPackageLessons.get().setLessonExam(lessonExam.get());
        educationPackageLessonsDao.save(educationPackageLessons.get());
        return new Result<>(true,200,"Güncelleme başarılı.");
    }
    @Override
    public Result<String> deleteEducationPackageLesson(Long id) {
        Optional<EducationPackageLessons> educationPackageLessons = educationPackageLessonsDao.findById(id);
        if(educationPackageLessons.isEmpty())
            return new Result<>(false,5005,"Geçersiz veri!");
        educationPackageLessonsDao.delete(educationPackageLessons.get());
        return new Result<>(true,200);
    }
    @Transactional
    @Override
    public Result<String> createClasses(EducationPackageClassesRequest request) {
        Optional<EducationPackage> educationPackage = educationPackageDao.findById(request.getEducationPackageId());
        if(educationPackage.isEmpty())
            return new Result<>(false,5005,"Geçersiz eğitim paketi!");
        List<EducationPackageClasses> control = educationPackageClassesDao.findAllByNameAndEducationPackageId(request.getName(),request.getEducationPackageId());
        if(!control.isEmpty())
            return new Result<>(false,5005,String.format("%s isimli eğitim paketine ait %s ismi ile sınıf mevcuttur!",educationPackage.get().getPackageName(),request.getName()));

        StringBuilder errorMessage = classesTimeControl(request.getEducationPackageLessonTimeInputs(),educationPackage.get(),request.getLessonTime());
        if (!errorMessage.isEmpty()) {
            return new Result<>(false, 5005, "Ders saatleri hatalı: " + errorMessage.toString());
        }
        for(EducationPackageLessonTimeInput timeInput : request.getEducationPackageLessonTimeInputs()){
            Optional<EducationPackageLessons> educationPackageLessons = educationPackageLessonsDao.findById(timeInput.getEducationPackageLessonId());
            if(educationPackageLessons.isEmpty())
                return new Result<>(false,5005,String.format("%s tarihi için oluşturduğunuz ders verisi geçersiz!",timeInput.getTime()));

        }
        EducationPackageClasses educationPackageClasses = EducationPackageClasses.builder()
                .name(request.getName())
                .quota(request.getQuota())
                .lessonTime(request.getLessonTime())
                .educationPackage(educationPackage.get())
                .build();
        educationPackageClassesDao.saveAndFlush(educationPackageClasses);

        return courseSchedule(request.getEducationPackageLessonTimeInputs(),educationPackageClasses);
    }
    @Override
    public DataResult<List<EducationPackageClassesOutput>> getEducationPackageClasses(Long id) {
        if(currentUserService.getToken().isBlank() || currentUserService.getToken().isEmpty())
            return new DataResult<>(false,5005,"Geçersiz token! Kullanıcı girişi saptanmadı!");
        List<EducationPackageClasses> classes = educationPackageClassesDao.findAll();
        if(Roles.ADMIN.toString().equals(currentUserService.getCurrentUserRole()) && id != null)
            classes = educationPackageClassesDao.findByEducationPackageIdAndQuota(id);
         else if(Roles.STUDENT.toString().equals(currentUserService.getCurrentUserRole()))
            classes = educationPackageClassesDao.findSubscribedClassesByStudentId(currentUserService.getCurrentUserId());
         else if(Roles.TEACHER.toString().equals(currentUserService.getCurrentUserRole()))
             classes = educationPackageClassesDao.findSubscribedClassesByTeacherId(currentUserService.getCurrentUserId());

        if(classes.isEmpty())
            return new DataResult<>(null,true,200);
        List<EducationPackageClassesOutput> outputs = classes.stream().map(
                output->  new EducationPackageClassesOutput(
                            output.getId(),
                            output.getName(),
                            output.getQuota(),
                            output.getLessonTime(),
                            output.getEducationPackage().getId(),
                            output.getEducationPackage().getPackageName(),
                            educationPackageSubscriptionDao.findAllByEducationPackageClassesId(output.getId()).size()
                        )
                ).collect(Collectors.toList());
        return new DataResult<>(outputs,true,200);
    }
    @Transactional
    @Override
    public Result<String> updateEducationPackageClasses(UpdateEducationPackageClassesRequest request) {
        Optional<EducationPackageClasses> educationPackageClasses = educationPackageClassesDao.findById(request.getId());
        if(educationPackageClasses.isEmpty())
            return new Result<>(false,5005,"Geçersiz eğitim paketi!");
        List<EducationPackageClasses> nameControl = educationPackageClassesDao.findAllByIdNotAndNameAndEducationPackageId(request.getId(),request.getName(),educationPackageClasses.get().getEducationPackage().getId());
        if(!nameControl.isEmpty())
            return new Result<>(false,5005,String.format("%s eğitim paketine ait %s isimli başka bir sınıf var!",educationPackageClasses.get().getEducationPackage().getPackageName(),request.getName()));
        educationPackageClasses.get().setName(request.getName());
        educationPackageClasses.get().setLessonTime(request.getLessonTime());
        educationPackageClasses.get().setQuota(request.getQuota());
        educationPackageClassesDao.save(educationPackageClasses.get());
        return new Result<>(true,200,"Sınıf verileri başarılı bir şekilde güncelledi.");
    }
    @Transactional
    @Override
    public Result<String> updateEducationPackageClassesTime(UpdateEducationPackageClassesTimeRequest request) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy 'Saat' HH:mm", new Locale("tr", "TR"));
        Optional<EducationPackageLessonTime> educationPackageLessonTime = educationPackageLessonTimeDao.findById(request.getId());
        if(educationPackageLessonTime.isEmpty())
            return new Result<>(false,5005,"Geçersiz zaman verisi!");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneHourAfter = request.getTime().plusMinutes(educationPackageLessonTime.get().getEducationPackageClasses().getLessonTime());
        if (request.getTime().isBefore(now)) {
            return new Result<>(false, 5005, "Geçmiş tarihli ders tanımlanamaz!");
        }
        if (!educationPackageLessonTimeDao.control(
                educationPackageLessonTime.get().getEducationPackageClasses().getId(),
                request.getTime(),
                oneHourAfter,
                request.getId()
        ).isEmpty()) {
            return new Result<>(false, 5005,
                    String.format("%s tarihi için ders tanımlanamaz! Derslerin başlangıç zamanları arasında minimum %s dakika fark olmalıdır!",request.getTime().format(formatter), educationPackageLessonTime.get().getEducationPackageClasses().getLessonTime()));
        }
        LocalDateTime oldDate = educationPackageLessonTime.get().getTime();
        educationPackageLessonTime.get().setTime(request.getTime());
        educationPackageLessonTimeDao.save(educationPackageLessonTime.get());
        Optional<EducationPackageLessonTeacher> teacher = educationPackageLessonTeacherDao.findByEducationPackageClassesIdAndEducationPackageLessonsId(educationPackageLessonTime.get().getEducationPackageClasses().getId(),educationPackageLessonTime.get().getEducationPackageLessons().getId());
        if(teacher.isPresent()){
            MeetingDateUpdateRequest meetingDateUpdateRequest = MeetingDateUpdateRequest.builder()
                    .className(educationPackageLessonTime.get().getEducationPackageClasses().getEducationPackage().getPackageName()+" paketi "+educationPackageLessonTime.get().getEducationPackageClasses().getName())
                    .oldDate(oldDate)
                    .newDate(request.getTime())
                    .email(teacher.get().getUsers().getEmail())
                    .userName(teacher.get().getUsers().getFirstName()+" "+teacher.get().getUsers().getLastName())
                    .build();
            emailService.sendLessonTimeUpdate(meetingDateUpdateRequest);
        }

        for(EducationPackageSubscription subscription : educationPackageSubscriptionDao.findAllByEducationPackageId(educationPackageLessonTime.get().getEducationPackageClasses().getEducationPackage().getId())){
            MeetingDateUpdateRequest meetingDateUpdateRequest = MeetingDateUpdateRequest.builder()
                    .className(educationPackageLessonTime.get().getEducationPackageClasses().getEducationPackage().getPackageName()+" paketi "+educationPackageLessonTime.get().getEducationPackageClasses().getName())
                    .oldDate(oldDate)
                    .newDate(request.getTime())
                    .email(subscription.getUsers().getEmail())
                    .userName(subscription.getUsers().getFirstName()+" "+subscription.getUsers().getLastName())
                    .build();
            emailService.sendLessonTimeUpdate(meetingDateUpdateRequest);
        }
        return new Result<>(true,200,"Ders tarihi güncellendi.");
    }
    @Transactional
    @Override
    public Result<String> assignTeacherToLesson(AssignTeacherToLessonRequest request) {
        Optional<User> user = userDao.findById(request.getTeacherId());
        if(user.isEmpty() || !Roles.TEACHER.equals(user.get().getRole()))
            return new Result<>(false,5005,"Geçersiz kullanıcı");
        Optional<EducationPackageClasses> classes = educationPackageClassesDao.findById(request.getEducationPackageClassesId());
        if(classes.isEmpty())
            return new Result<>(false,5005,"Geçersiz sınıf!");
        Optional<EducationPackageLessons> lessons = educationPackageLessonsDao.findById(request.getEducationPackageLessonsId());
        if(lessons.isEmpty())
            return new Result<>(false,5005,"Geçersi ders!");
        Optional<EducationPackageLessonTeacher> educationPackageLessonTeacher =
                educationPackageLessonTeacherDao.findByEducationPackageClassesIdAndEducationPackageLessonsId(
                        request.getEducationPackageClassesId(),request.getEducationPackageLessonsId());
        if(educationPackageLessonTeacher.isPresent()){
            String oldTeacherName = educationPackageLessonTeacher.get().getUsers().getFirstName()+" "+educationPackageLessonTeacher.get().getUsers().getLastName();
            educationPackageLessonTeacher.get().setUsers(user.get());
            educationPackageLessonTeacherDao.save(educationPackageLessonTeacher.get());
            return new Result<>(true,200,String.format(
                    "%s sınıfının %s dersi öğretmenin güncellendi. Önceki eğitmen: %s , Yeni eğitmen: %s",
                    educationPackageLessonTeacher.get().getEducationPackageClasses().getName(),
                    educationPackageLessonTeacher.get().getEducationPackageLessons().getLessonExam().getLesson().getName(),
                    oldTeacherName,
                    user.get().getFirstName()+" "+user.get().getLastName()
            ));
        }
        EducationPackageLessonTeacher entity = EducationPackageLessonTeacher.builder()
                .users(user.get())
                .educationPackageLessons(lessons.get())
                .educationPackageClasses(classes.get())
                .build();
        educationPackageLessonTeacherDao.save(entity);
        return new Result<>(true,200,String.format("%s sınıfının %s dersine %s eğitmenin atanmıştır.",
                classes.get().getName(),
                lessons.get().getLessonExam().getLesson().getName(),
                user.get().getFirstName()+" "+user.get().getLastName()
        ));
    }
    @Transactional
    @Override
    public Result<String> assignStudentToClasses(AssignStudentToClassesRequest request) {
        Optional<EducationPackageClasses> classes = educationPackageClassesDao.findById(request.getClassesId());
        if(classes.isEmpty())
            return new Result<>(false,5005,"Geçersiz sınıf!");
        List<EducationPackageSubscription> subscriptions = educationPackageSubscriptionDao.findAllByEducationPackageClassesId(request.getClassesId());
        if(request.getStudentCount() > classes.get().getQuota())
            return new Result<>(false,5005,String.format("Belirtmiş olduğunuz öğrenci sayısı sınıfın kontenjanından fazladır. Sınıfın kontenjanı: %d",classes.get().getQuota()));
        if(subscriptions.size() >= classes.get().getQuota())
            return new Result<>(false,5005,"Bu sınıfın kontenjanı dolmuştur!");

        List<EducationPackageSubscription> students = educationPackageSubscriptionDao.findAllByEducationPackageClassesIdAndEducationPackageId(null,classes.get().getEducationPackage().getId());
        if (students.isEmpty()) {
            return new Result<>(false, 5005, "Kaydı yapılacak öğrenci bulunamadı!");
        }
        int availableQuota = classes.get().getQuota() - subscriptions.size();
        int studentCount = Math.min(request.getStudentCount(), availableQuota);
        int studentsToAssign = Math.min(studentCount,students.size());
        for (int i = 0; i < studentsToAssign; i++) {
            EducationPackageSubscription subscription = students.get(i);
            subscription.setEducationPackageClasses(classes.get());
            subscription.setUpdatedAt(new Date());
            educationPackageSubscriptionDao.save(subscription);
        }

        return new Result<>(true, 200,
                String.format("%d öğrencinin sınıfa kaydı yapıldı.", studentsToAssign));
    }
    @Override
    public DataResult<List<EducationPackageLessonTimeOutput>> getLessonTimes(Long id) {
        if(currentUserService.getToken().isEmpty() || currentUserService.getToken().isBlank())
            return new DataResult<>(false,5005,"Geçersiz token!");
        if(Roles.TEACHER.toString().equals(currentUserService.getCurrentUserRole())){
            Optional<EducationPackageLessonTeacher> teacher = educationPackageLessonTeacherDao.findByEducationPackageClassesIdAndUsersId(id,currentUserService.getCurrentUserId());
            if(teacher.isEmpty())
                return new DataResult<>(false,5005,"Geçersiz sınıf!");
        } else if(Roles.STUDENT.toString().equals(currentUserService.getCurrentUserRole())){
            Optional<EducationPackageSubscription> student = educationPackageSubscriptionDao.findByEducationPackageClassesIdAndUsersId(id,currentUserService.getCurrentUserId());
            if (student.isEmpty())
                return new DataResult<>(false,5005,"Geçersiz sınıf!");
        }
        List<EducationPackageLessonTime> data = educationPackageLessonTimeDao.findAllByEducationPackageClassesId(id);
        if(data.isEmpty())
            return new DataResult<>(null,true,200);
        List<EducationPackageLessonTimeOutput> outputs = data.stream().map(
                output -> {
                    Optional<EducationPackageLessonTeacher> educationPackageLessonTeacher =
                            educationPackageLessonTeacherDao.findByEducationPackageClassesIdAndEducationPackageLessonsId(id,output.getEducationPackageLessons().getId());
                    return new EducationPackageLessonTimeOutput(
                            output.getId(),
                            output.getTime(),
                            output.getEducationPackageLessons().getId(),
                            output.getEducationPackageLessons().getLessonExam().getLesson().getName(),
                            educationPackageLessonTeacher.map(packageLessonTeacher -> packageLessonTeacher.getUsers().getFirstName() + " " + packageLessonTeacher.getUsers().getLastName()).orElse(null),
                            educationPackageLessonTeacher.map(lessonTeacher -> lessonTeacher.getUsers().getId()).orElse(null)
                            );
                }
        ).collect(Collectors.toList());
        return new DataResult<>(outputs,true,200);
    }
    @Override
    public DataResult<List<TeachersOutput>> getTeachers(Integer id) {
        Optional<LessonExam> lessonExam = lessonExamDao.findById(id);
        if(lessonExam.isEmpty())
            return new DataResult<>(false,5005,"Geçersiz sınav!");
        List<TeacherLesson> teacherLessons = teacherLessonDao.findAllByLessonExamIdAndUserTeacherSuperActivate(id,true);
        if(teacherLessons.isEmpty())
            return new DataResult<>(null,true,200);
        List<TeachersOutput> outputs = teacherLessons.stream().map(
                index-> new TeachersOutput(
                        index.getUserTeacher().getId(),
                        index.getUserTeacher().getFirstName(),
                        index.getUserTeacher().getLastName(),
                        index.getLessonExam().getSubExam().getName(),
                        index.getLessonExam().getLesson().getName(),
                        index.getUserTeacher().getPictureUrl(),
                        index.getUserTeacher().getVideoUrl()
                )
        ).collect(Collectors.toList());
        return new DataResult<>(outputs,true,200);
    }
    private boolean applyFilter(EducationPackage educationPackage, String userRole, boolean isAuthenticated, UUID userId) {
        int quota = educationPackage.getQuota();
        int subscriptionCount = educationPackageSubscriptionDao.findAllByEducationPackageId(educationPackage.getId()).size();
        boolean isSubscribed = isAuthenticated && userId != null && educationPackageSubscriptionDao.findByUsersIdAndEducationPackageId(userId, educationPackage.getId()).isPresent();

        if (!isAuthenticated) {
            return quota > subscriptionCount;
        } else if (userRole != null && Roles.ADMIN.toString().equals(userRole)) {
            return true;
        } else if (userRole != null && Roles.STUDENT.toString().equals(userRole)) {
            return quota > subscriptionCount || isSubscribed;
        }
        return false;
    }
    private EducationPackageOutput mapToOutput(EducationPackage educationPackage, String userRole, UUID userId) {
        ProductStatusEnum productStatus = ProductStatusEnum.NONE;
        Integer studentCount = null;
        if (userRole != null && Roles.STUDENT.toString().equals(userRole) && userId != null) {
            if (educationPackageSubscriptionDao.findByUsersIdAndEducationPackageId(userId, educationPackage.getId()).isPresent()) {
                productStatus = ProductStatusEnum.SUBSCRIPTION;
            } else if (shoppingCartDao.findByUsersIdAndEducationPackageId(userId, educationPackage.getId()).isPresent()) {
                productStatus = ProductStatusEnum.BASKET;
            }
        } else if(userRole != null && Roles.ADMIN.toString().equals(userRole) && userId != null){
            studentCount = educationPackageSubscriptionDao.findAllByEducationPackageId(educationPackage.getId()).size();
        }
        return new EducationPackageOutput(
                educationPackage.getId(),
                educationPackage.getPackageName(),
                educationPackage.getDescription(),
                educationPackage.getPrice(),
                educationPackage.getQuota(),
                productStatus,
                studentCount,
                educationPackage.getDiscountPrice()
        );
    }
    private StringBuilder classesTimeControl(List<EducationPackageLessonTimeInput> input, EducationPackage educationPackage,Integer lessonTime) {
        StringBuilder errorMessage = new StringBuilder();

        if (input == null || input.isEmpty()) {
            errorMessage.append("En az bir ders zamanı belirtilmelidir! ");
            return errorMessage;
        }

        // 1. Tarih kontrolleri
        List<LocalDateTime> times = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 0; i < input.size(); i++) {
            EducationPackageLessonTimeInput timeInput = input.get(i);

            if (timeInput.getTime() == null) {
                errorMessage.append(String.format("%d. ders için tarih belirtilmelidir! ", i + 1));
                continue;
            }

            if (timeInput.getTime().isBefore(now)) {
                errorMessage.append(String.format("%d. ders için geçmiş tarih seçilemez! ", i + 1));
                continue;
            }

            times.add(timeInput.getTime());
        }
        // 2. Aynı hafta kontrolü
        if (!times.isEmpty()) {
            LocalDateTime firstDate = times.get(0);

            // İlk tarihin haftasının başlangıç ve bitiş tarihlerini hesapla
            LocalDateTime weekStart = firstDate.with(DayOfWeek.MONDAY).withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime weekEnd = weekStart.plusWeeks(1).minusNanos(1);

            for (LocalDateTime time : times) {
                if (time.isBefore(weekStart) || time.isAfter(weekEnd)) {
                    errorMessage.append("Tüm dersler aynı hafta içerisinde olmalıdır! ");
                    break;
                }
            }
        }
        // 3. Aynı tarih kontrolü
        Set<LocalDateTime> uniqueTimes = new HashSet<>(times);
        if (uniqueTimes.size() != times.size()) {
            errorMessage.append("Aynı tarih ve saatte birden fazla ders tanımlanamaz! ");
        }
        // 4. Dersler arası minimum süre kontrolü
        List<LocalDateTime> sortedTimes = times.stream()
                .sorted()
                .collect(Collectors.toList());

        for (int i = 0; i < sortedTimes.size() - 1; i++) {
            LocalDateTime current = sortedTimes.get(i);
            LocalDateTime next = sortedTimes.get(i + 1);

            if (Duration.between(current, next).toMinutes() < lessonTime) {
                errorMessage.append("Dersler arasında en az "+ lessonTime +" dakika ara olmalıdır! ");
                break;
            }
        }
        // 5. Eğitim paketindeki tüm dersleri al
        List<EducationPackageLessons> allLessonsInPackage = educationPackageLessonsDao
                .findByEducationPackageId(educationPackage.getId());

        if (allLessonsInPackage.isEmpty()) {
            errorMessage.append("Bu eğitim paketinde tanımlı ders bulunamadı! ");
            return errorMessage;
        }
        // 6. Girilen ders ID'lerini topla
        Set<Long> inputLessonIds = input.stream()
                .map(EducationPackageLessonTimeInput::getEducationPackageLessonId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        // 7. Eksik dersleri bul
        List<String> missingLessons = new ArrayList<>();
        for (EducationPackageLessons lesson : allLessonsInPackage) {
            if (!inputLessonIds.contains(lesson.getId())) {
                missingLessons.add(lesson.getLessonExam().getLesson().getName());
            }
        }
        if (!missingLessons.isEmpty()) {
            errorMessage.append(String.format("Eksik dersler: %s. Tüm dersler için zaman belirtilmelidir! ",
                    String.join(", ", missingLessons)));
        }
        // 8. Geçersiz ders ID kontrolü
        Set<Long> validLessonIds = allLessonsInPackage.stream()
                .map(EducationPackageLessons::getId)
                .collect(Collectors.toSet());

        for (Long inputLessonId : inputLessonIds) {
            if (!validLessonIds.contains(inputLessonId)) {
                errorMessage.append(String.format("Ders ID %d bu eğitim paketine ait değil! ", inputLessonId));
            }
        }
        // 9. Haftalık ders saati kontrolü
        Map<Long, Long> lessonTimeCountMap = input.stream()
                .filter(timeInput -> timeInput.getEducationPackageLessonId() != null)
                .collect(Collectors.groupingBy(
                        EducationPackageLessonTimeInput::getEducationPackageLessonId,
                        Collectors.counting()
                ));

        for (EducationPackageLessons lesson : allLessonsInPackage) {
            Long lessonId = lesson.getId();
            String lessonName = lesson.getLessonExam().getLesson().getName();
            Integer weeklyLessonHours = lesson.getWeeklyLessonHours();

            if (weeklyLessonHours == null) {
                errorMessage.append(String.format("%s dersi için haftalık ders saati tanımlı değil! ", lessonName));
                continue;
            }

            Long inputCount = lessonTimeCountMap.getOrDefault(lessonId, 0L);

            if (inputCount.intValue() != weeklyLessonHours) {
                errorMessage.append(String.format("%s dersi için %d ders saati girilmeli, ancak %d girildi. ",
                        lessonName, weeklyLessonHours, inputCount));
            }
        }
        return errorMessage;
    }
    private Result<String> courseSchedule(List<EducationPackageLessonTimeInput> timeInputs,EducationPackageClasses educationPackageClasses){
        Map<Long, List<EducationPackageLessonTimeInput>> lessonTimeInputsByLessonId = timeInputs.stream()
                .collect(Collectors.groupingBy(EducationPackageLessonTimeInput::getEducationPackageLessonId));

        for (Map.Entry<Long, List<EducationPackageLessonTimeInput>> entry : lessonTimeInputsByLessonId.entrySet()) {
            Long lessonId = entry.getKey();
            List<EducationPackageLessonTimeInput> inputs = entry.getValue();

            Optional<EducationPackageLessons> educationPackageLesson = educationPackageLessonsDao.findById(lessonId);
            if (educationPackageLesson.isEmpty()) {
                educationPackageClassesDao.delete(educationPackageClasses);
                return new Result<>(false, 5005, String.format("Ders ID %d için geçersiz ders kaydı!", lessonId));
            }

            Integer weeklyLessonHours = educationPackageLesson.get().getWeeklyLessonHours();
            Integer totalLessonHours = educationPackageLesson.get().getTotalLessonHours();
            if (weeklyLessonHours == null || totalLessonHours == null || weeklyLessonHours == 0) {
                educationPackageClassesDao.delete(educationPackageClasses);
                return new Result<>(false, 5005, String.format("%s dersi için haftalık veya toplam ders saati tanımlı değil!",
                        educationPackageLesson.get().getLessonExam().getLesson().getName()));
            }

            int weeks = (int) Math.ceil((double) totalLessonHours / weeklyLessonHours);
            if (weeks <= 0) {
                educationPackageClassesDao.delete(educationPackageClasses);
                return new Result<>(false, 5005, String.format("%s dersi için geçersiz hafta sayısı!",
                        educationPackageLesson.get().getLessonExam().getLesson().getName()));
            }

            for (int week = 0; week < weeks; week++) {
                for (EducationPackageLessonTimeInput input : inputs) {
                    LocalDateTime baseTime = input.getTime();
                    // Haftayı ekle (ardışık haftalar için)
                    LocalDateTime lessonTime = baseTime.plusWeeks(week);

                    EducationPackageLessonTime lessonTimeEntity = EducationPackageLessonTime.builder()
                            .time(lessonTime)
                            .educationPackageClasses(educationPackageClasses)
                            .educationPackageLessons(educationPackageLesson.get())
                            .build();
                    educationPackageLessonTimeDao.save(lessonTimeEntity);
                }
            }
        }

        return new Result<>(true, 200, "Sınıf ve ders saatleri başarıyla oluşturuldu!");
    }
}
