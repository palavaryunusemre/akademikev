package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Classes;
import com.eva.akademikev.entities.concretes.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionDao extends JpaRepository<Subscription,Integer> {
    long countByClassesAndStatus(Classes selectedClass, boolean b);

    List<Subscription> findByClassesIdAndStatus(int classId, boolean status);

    List<Subscription> findByClassesId(int id);
}
