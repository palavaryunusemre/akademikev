package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.EducationPackageClasses;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EducationPackageClassesDao extends JpaRepository<EducationPackageClasses,Long> {
    List<EducationPackageClasses> findAllByNameAndEducationPackageId(String name, Long educationPackageId);
    List<EducationPackageClasses> findAllByIdNotAndNameAndEducationPackageId(Long id, String name, Long educationPackageId);
}
