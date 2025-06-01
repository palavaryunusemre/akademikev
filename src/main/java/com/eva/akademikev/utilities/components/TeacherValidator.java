package com.eva.akademikev.utilities.components;

import com.eva.akademikev.dataAccess.abstracts.ClassesDao;
import com.eva.akademikev.services.concretes.CurrentUserService;
import com.eva.akademikev.types.dtos.output.TeacherClassOutput;
import com.eva.akademikev.types.dtos.output.TeacherSearchOutput;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class TeacherValidator {
    @Autowired
    private ClassesDao classRepository;

    @Autowired
    private CurrentUserService currentUserService;

    /**
     * Öğretmen listesindeki her öğretmenin, mevcut öğrenci için abonelik yapılabilecek
     * en az bir sınıfı olup olmadığını kontrol eder.
     *
     * @param teachers Kontrol edilecek öğretmen listesi
     * @return Tüm öğretmenler için abonelik yapılabilecek sınıf varsa true, yoksa false
     */
    public boolean hasValidSubscriptions(List<TeacherSearchOutput> teachers) {
        UUID studentId = currentUserService.getCurrentUserId();

        if (studentId == null) {
            return false;
        }

        for (TeacherSearchOutput teacher : teachers) {
            List<TeacherClassOutput> availableClasses =
                    classRepository.getTeacherClasses(teacher.getTeacherId(), studentId);

            if (availableClasses.isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
