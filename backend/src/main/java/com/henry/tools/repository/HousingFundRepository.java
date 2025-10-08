package com.henry.tools.repository;

import com.henry.tools.entity.HousingFund;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HousingFundRepository extends JpaRepository<HousingFund, Integer> {
    List<HousingFund> findByCityName(String cityName);
    HousingFund findFirstByCityName(String cityName);
}

