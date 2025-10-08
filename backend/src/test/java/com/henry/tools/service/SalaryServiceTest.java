package com.henry.tools.service;

import com.henry.tools.entity.City;
import com.henry.tools.entity.TaxDeduction;
import com.henry.tools.entity.SocialInsuranceType;
import com.henry.tools.entity.HousingFund;
import com.henry.tools.repository.CityRepository;
import com.henry.tools.repository.TaxDeductionRepository;
import com.henry.tools.repository.SocialInsuranceTypeRepository;
import com.henry.tools.repository.HousingFundRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SalaryServiceTest {
    @Test
    void testCumulativeTaxCalculation_basic() {
        CityRepository cityRepository = Mockito.mock(CityRepository.class);
        TaxDeductionRepository taxDeductionRepository = Mockito.mock(TaxDeductionRepository.class);
        SocialInsuranceTypeRepository socialInsuranceTypeRepository = Mockito.mock(SocialInsuranceTypeRepository.class);
        HousingFundRepository housingFundRepository = Mockito.mock(HousingFundRepository.class);

        City city = new City();
        city.setName("测试城市");
        Mockito.when(cityRepository.findByName("测试城市")).thenReturn(city);
        Mockito.when(taxDeductionRepository.findAllById(List.of(1))).thenReturn(List.of(new TaxDeduction(1, "专项扣除", 1000)));
        SocialInsuranceType insurance = new SocialInsuranceType();
        insurance.setEmployeeRatio(0.08);
        insurance.setBaseLower(3000);
        insurance.setBaseUpper(20000);
        Mockito.when(socialInsuranceTypeRepository.findByCityName("测试城市")).thenReturn(List.of(insurance));
        HousingFund fund = new HousingFund();
        fund.setEmployeeRatio(0.07);
        fund.setBaseLower(3000);
        fund.setBaseUpper(20000);
        Mockito.when(housingFundRepository.findFirstByCityName("测试城市")).thenReturn(fund);

        SalaryService service = new SalaryService(cityRepository, taxDeductionRepository, socialInsuranceTypeRepository, housingFundRepository);
        SalaryService.SalaryRequest req = new SalaryService.SalaryRequest();
        req.setPreTaxSalary(10000);
        req.setCityName("测试城市");
        req.setDeductionIds(List.of(1));
        req.setCumulativeIncome(60000);
        req.setCumulativeSocialSecurity(8000);
        req.setCumulativeDeduction(3000);
        req.setCumulativePaidTax(0);
        req.setMonths(6);

        Map<String, Object> result = service.calculateSalary(req);
        assertEquals(10000.0, (double)result.get("preTaxSalary"));
        assertEquals("测试城市", result.get("city"));
        assertTrue((double)result.get("currentMonthTax") > 0);
        assertTrue((double)result.get("afterTaxSalary") > 0);
    }

    @Test
    void testCumulativeTaxCalculation_zeroTaxable() {
        CityRepository cityRepository = Mockito.mock(CityRepository.class);
        TaxDeductionRepository taxDeductionRepository = Mockito.mock(TaxDeductionRepository.class);
        SocialInsuranceTypeRepository socialInsuranceTypeRepository = Mockito.mock(SocialInsuranceTypeRepository.class);
        HousingFundRepository housingFundRepository = Mockito.mock(HousingFundRepository.class);

        City city = new City();
        city.setName("测试城市");
        Mockito.when(cityRepository.findByName("测试城市")).thenReturn(city);
        Mockito.when(taxDeductionRepository.findAllById(List.of())).thenReturn(List.of());
        Mockito.when(socialInsuranceTypeRepository.findByCityName("测试城市")).thenReturn(List.of());
        Mockito.when(housingFundRepository.findFirstByCityName("测试城市")).thenReturn(null);

        SalaryService service = new SalaryService(cityRepository, taxDeductionRepository, socialInsuranceTypeRepository, housingFundRepository);
        SalaryService.SalaryRequest req = new SalaryService.SalaryRequest();
        req.setPreTaxSalary(5000);
        req.setCityName("测试城市");
        req.setDeductionIds(List.of());
        req.setCumulativeIncome(30000);
        req.setCumulativeSocialSecurity(0);
        req.setCumulativeDeduction(0);
        req.setCumulativePaidTax(0);
        req.setMonths(6);

        Map<String, Object> result = service.calculateSalary(req);
        assertEquals(0.0, (double)result.get("currentMonthTax"));
        assertTrue((double)result.get("afterTaxSalary") > 0);
    }

    @Test
    void testCumulativeTaxCalculation_alreadyPaid() {
        CityRepository cityRepository = Mockito.mock(CityRepository.class);
        TaxDeductionRepository taxDeductionRepository = Mockito.mock(TaxDeductionRepository.class);
        SocialInsuranceTypeRepository socialInsuranceTypeRepository = Mockito.mock(SocialInsuranceTypeRepository.class);
        HousingFundRepository housingFundRepository = Mockito.mock(HousingFundRepository.class);

        City city = new City();
        city.setName("测试城市");
        Mockito.when(cityRepository.findByName("测试城市")).thenReturn(city);
        Mockito.when(taxDeductionRepository.findAllById(List.of())).thenReturn(List.of());
        Mockito.when(socialInsuranceTypeRepository.findByCityName("测试城市")).thenReturn(List.of());
        Mockito.when(housingFundRepository.findFirstByCityName("测试城市")).thenReturn(null);

        SalaryService service = new SalaryService(cityRepository, taxDeductionRepository, socialInsuranceTypeRepository, housingFundRepository);
        SalaryService.SalaryRequest req = new SalaryService.SalaryRequest();
        req.setPreTaxSalary(10000);
        req.setCityName("测试城市");
        req.setDeductionIds(List.of());
        req.setCumulativeIncome(120000);
        req.setCumulativeSocialSecurity(10000);
        req.setCumulativeDeduction(5000);
        req.setCumulativePaidTax(5000);
        req.setMonths(12);

        Map<String, Object> result = service.calculateSalary(req);
        assertTrue((double)result.get("currentMonthTax") >= 0);
        assertTrue((double)result.get("afterTaxSalary") > 0);
    }
}

