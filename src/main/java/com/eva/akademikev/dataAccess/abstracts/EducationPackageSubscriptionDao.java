package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.EducationPackageSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EducationPackageSubscriptionDao extends JpaRepository<EducationPackageSubscription,Long> {
    List<EducationPackageSubscription> findAllByEducationPackageId(Long id);

    Optional<EducationPackageSubscription> findByUsersIdAndEducationPackageId(UUID currentUserId, Long id);

    List<EducationPackageSubscription> findAllByEducationPackageClassesId(Long classesId);

    Optional<EducationPackageSubscription> findByEducationPackageClassesIdAndUsersId(Long id, UUID currentUserId);

    List<EducationPackageSubscription> findAllByEducationPackageClassesIdAndEducationPackageId(Long classesId, Long educationPackageId);
}
