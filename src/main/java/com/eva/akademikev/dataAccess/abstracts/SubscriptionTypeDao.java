package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.SubscriptionType;
import com.eva.akademikev.enums.ClassType;
import com.eva.akademikev.types.dtos.output.SubscriptionTypeOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SubscriptionTypeDao extends JpaRepository<SubscriptionType, Integer> {
    Optional<SubscriptionType> findByClassType(ClassType classType);
    @Query(value = "Select new com.eva.akademikev.types.dtos.output.SubscriptionTypeOutput (st.id, st.name, st.description, st.classType,st.price) AS name From SubscriptionType st")
    List<SubscriptionTypeOutput> getAllSubscriptionType();
    @Modifying
    @Query("Update SubscriptionType Set name = :name, description = :description, price = :price Where id = :id")
    int updateSubscriptionType(int id, String name, String description, Double price);
    @Query("from SubscriptionType where discounts.id = :id")
    List<SubscriptionType> findByDiscountsId(Long id);
}
