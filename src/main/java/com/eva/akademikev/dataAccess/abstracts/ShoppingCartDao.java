package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.ShoppingCart;
import com.eva.akademikev.enums.ClassType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShoppingCartDao extends JpaRepository<ShoppingCart, Long> {
    List<ShoppingCart> findByUsersIdAndStatus(UUID id,boolean status);
    Optional<ShoppingCart> findByUsersIdAndClassesId(UUID studentId, int classId);
    Optional<ShoppingCart> findByCouponsCouponCode(String coupon);
    List<ShoppingCart> findAllByUsersIdAndStatusAndClassesClassType(UUID userId, boolean status, ClassType classType);
    Optional<ShoppingCart> findByUsersIdAndMockExamId(UUID studentId, UUID mockExamId);
    void deleteAllByMockExamIdAndStatus(UUID id, boolean status);
    Optional<ShoppingCart> findByUsersIdAndEducationPackageId(UUID currentUserId, Long id);
    List<ShoppingCart> findAllByUsersIdAndStatusAndClassesUserId(UUID studentId, boolean b, UUID id);
}
