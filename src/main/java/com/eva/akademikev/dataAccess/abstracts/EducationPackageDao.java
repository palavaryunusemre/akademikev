package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.EducationPackage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EducationPackageDao extends JpaRepository<EducationPackage,Long> {
    Optional<EducationPackage> findByPackageName(String packageName);
    boolean existsByPackageNameAndIdNot(String packageName, Long id);
}
