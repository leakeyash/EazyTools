package com.henry.tools.repository;

import com.henry.tools.entity.SocialInsuranceType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SocialInsuranceTypeRepository extends JpaRepository<SocialInsuranceType, Integer> {
    List<SocialInsuranceType> findByCityName(String cityName);
}

