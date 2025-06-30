package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.EducationPackageService;
import com.eva.akademikev.dataAccess.abstracts.*;
import com.eva.akademikev.entities.concretes.EducationPackage;
import com.eva.akademikev.entities.concretes.EducationPackageLessons;
import com.eva.akademikev.entities.concretes.LessonExam;
import com.eva.akademikev.enums.ProductStatusEnum;
import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.output.EducationPackageLessonOutput;
import com.eva.akademikev.types.dtos.output.EducationPackageOutput;
import com.eva.akademikev.types.request.CreateEducationPackageRequest;
import com.eva.akademikev.types.dtos.input.EducationPackageLessonInputs;
import com.eva.akademikev.types.request.EducationPackageLessonRequest;
import com.eva.akademikev.types.request.EducationPackageRequest;
import com.eva.akademikev.types.request.UpdateEducationPackageLessonRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

            List<EducationPackageLessons> control = educationPackageLessonsDao.findByEducationPackageId(inputs.getEducationPackageId());
            if(!control.isEmpty())
                return new Result<>(false,5005,String.format("%s eğitim paketi için daha önce dersler tanımlanmıştır!",
                        control.get(0).getEducationPackage().getPackageName()));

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
            return new Result<>(true, 200,"Eğitim paketi dersleri başarıyla oluşturuldu");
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
        if (userRole != null && Roles.STUDENT.toString().equals(userRole) && userId != null) {
            if (educationPackageSubscriptionDao.findByUsersIdAndEducationPackageId(userId, educationPackage.getId()).isPresent()) {
                productStatus = ProductStatusEnum.SUBSCRIPTION;
            } else if (shoppingCartDao.findByUsersIdAndEducationPackageId(userId, educationPackage.getId()).isPresent()) {
                productStatus = ProductStatusEnum.BASKET;
            }
        }
        return new EducationPackageOutput(
                educationPackage.getId(),
                educationPackage.getPackageName(),
                educationPackage.getDescription(),
                educationPackage.getPrice(),
                educationPackage.getQuota(),
                productStatus
        );
    }
}
