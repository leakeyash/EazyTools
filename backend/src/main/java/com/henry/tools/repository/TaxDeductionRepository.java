package com.henry.tools.repository;

import com.henry.tools.entity.TaxDeduction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxDeductionRepository extends JpaRepository<TaxDeduction, Integer> {
}

