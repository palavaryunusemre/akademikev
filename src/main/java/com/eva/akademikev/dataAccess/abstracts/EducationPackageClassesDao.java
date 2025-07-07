package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.EducationPackageClasses;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface EducationPackageClassesDao extends JpaRepository<EducationPackageClasses,Long> {
    List<EducationPackageClasses> findAllByNameAndEducationPackageId(String name, Long educationPackageId);
    List<EducationPackageClasses> findAllByIdNotAndNameAndEducationPackageId(Long id, String name, Long educationPackageId);
    @Query("SELECT epc FROM EducationPackageClasses epc " +
            "LEFT JOIN epc.educationPackageSubscriptions eps " +
            "WHERE epc.educationPackage.id = :id " +
            "GROUP BY epc " +
            "HAVING COUNT(eps) < epc.quota OR epc.quota IS NULL")
    List<EducationPackageClasses> findByEducationPackageIdAndQuota(Long id);
    @Query("SELECT epc FROM EducationPackageClasses epc " +
            "JOIN epc.educationPackageSubscriptions eps " +
            "WHERE eps.users.id = :studentId")
    List<EducationPackageClasses> findSubscribedClassesByStudentId(UUID studentId);

    @Query("SELECT epc FROM EducationPackageClasses epc " +
            "JOIN epc.educationPackageLessonTeachers eplt " +
            "WHERE eplt.users.id = :teacherId")
    List<EducationPackageClasses> findSubscribedClassesByTeacherId(UUID teacherId);
}
