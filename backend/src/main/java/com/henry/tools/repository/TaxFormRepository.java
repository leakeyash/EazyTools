package com.henry.tools.repository;

import com.henry.tools.entity.TaxForm;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxFormRepository extends JpaRepository<TaxForm, Integer> {
}

