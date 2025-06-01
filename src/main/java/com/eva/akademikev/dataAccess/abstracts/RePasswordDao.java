package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.RePassword;
import com.eva.akademikev.entities.concretes.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface RePasswordDao extends JpaRepository<RePassword,Integer> {
    @Transactional
    void deleteAllByUsers(User existingUser);
    Optional<RePassword> findByUsersAndCode(User user, String code);
}
