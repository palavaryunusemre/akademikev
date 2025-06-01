package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Token;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenDao extends JpaRepository<Token,Long> {
    Optional<Token> findByToken(String tokenFromContext);
}
