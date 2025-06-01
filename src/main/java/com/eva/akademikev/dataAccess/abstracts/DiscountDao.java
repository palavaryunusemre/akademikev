package com.eva.akademikev.dataAccess.abstracts;

import com.eva.akademikev.entities.concretes.Discount;
import com.eva.akademikev.types.dtos.output.DiscountOutput;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DiscountDao extends JpaRepository<Discount,Long> {
    @Query("select new com.eva.akademikev.types.dtos.output.DiscountOutput(id,text,proportion) from Discount")
    List<DiscountOutput> getDiscount();
}
