package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.StudentCourseRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRequestDao extends JpaRepository<StudentCourseRequest,Long> {
}
