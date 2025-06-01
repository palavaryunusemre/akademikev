package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.ReferenceCode;
import com.eva.akademikev.types.dtos.output.GetReferenceOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReferenceCodeDao extends JpaRepository<ReferenceCode, Integer> {
    @Query("From ReferenceCode Where code = :code AND status = true")
    ReferenceCode control(String code);
    ReferenceCode findByCompanyName(String companyName);
    @Query("SELECT new com.eva.akademikev.types.dtos.output.GetReferenceOutput(" +
            "rc.id, rc.companyName, rc.code, " +
            "COUNT(u.id), " +
            "(SELECT COUNT(DISTINCT st.userStudent.id) FROM StudentTeacher st WHERE st.userStudent IN (SELECT ru FROM User ru WHERE ru.referenceCode = rc))) " +
            "FROM ReferenceCode rc " +
            "LEFT JOIN rc.users u " +
            "WHERE rc.status = true " +
            "GROUP BY rc.id, rc.companyName, rc.code")
    List<GetReferenceOutput> get();

    @Modifying
    @Query("update ReferenceCode set companyName = :companyName, code = :code, status = true where id = :id")
    int update(int id, String companyName, String code);

    @Modifying
    @Query("update ReferenceCode set status = false where id = :id")
    int updateStatus(int id);
}
