package com.eva.akademikev.business.concretes;

import com.eva.akademikev.business.abstracts.EducationPackageService;
import com.eva.akademikev.dataAccess.abstracts.EducationPackageDao;
import com.eva.akademikev.dataAccess.abstracts.EducationPackageSubscriptionDao;
import com.eva.akademikev.dataAccess.abstracts.ShoppingCartDao;
import com.eva.akademikev.entities.concretes.EducationPackage;
import com.eva.akademikev.enums.ProductStatusEnum;
import com.eva.akademikev.enums.Roles;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.output.EducationPackageOutput;
import com.eva.akademikev.types.request.CreateEducationPackageRequest;
import com.eva.akademikev.types.request.EducationPackageRequest;
import com.eva.akademikev.utilities.result.DataResult;
import com.eva.akademikev.utilities.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EducationPackageManager implements EducationPackageService {
    private final EducationPackageDao educationPackageDao;
    private final CurrentUserService currentUserService;
    private final EducationPackageSubscriptionDao educationPackageSubscriptionDao;
    private final ShoppingCartDao shoppingCartDao;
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
