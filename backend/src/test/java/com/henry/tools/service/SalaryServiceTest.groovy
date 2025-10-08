package com.henry.tools.service

import com.henry.tools.entity.City
import com.henry.tools.entity.SocialInsuranceType
import com.henry.tools.entity.HousingFund
import com.henry.tools.entity.TaxDeduction
import com.henry.tools.model.SalaryRequest
import com.henry.tools.repository.CityRepository
import com.henry.tools.repository.TaxDeductionRepository
import com.henry.tools.repository.SocialInsuranceTypeRepository
import com.henry.tools.repository.HousingFundRepository
import spock.lang.Specification

class SalaryServiceTest extends Specification {
    CityRepository cityRepository
    TaxDeductionRepository taxDeductionRepository
    SocialInsuranceTypeRepository socialInsuranceTypeRepository
    HousingFundRepository housingFundRepository
    SalaryService salaryService

    def setup() {
        cityRepository = Mock()
        taxDeductionRepository = Mock()
        socialInsuranceTypeRepository = Mock()
        housingFundRepository = Mock()
        salaryService = new SalaryService(cityRepository, taxDeductionRepository, socialInsuranceTypeRepository, housingFundRepository)
    }

    def "CalculateSalary for Shanghai"() {
        given: "Mock data for Shanghai"
        def shCity = new City(id: 1, name: "上海", baseSocialSecurity: 7000, baseHousingFund: 7000)
        def shInsuranceList = [
                new SocialInsuranceType(name: "养老保险", cityName: "上海", baseLower: 7460, baseUpper: 37302, employerRatio: 0.16, employeeRatio: 0.08),
                new SocialInsuranceType(name: "医疗生育保险", cityName: "上海", baseLower: 7460, baseUpper: 37302, employerRatio: 0.09, employeeRatio: 0.02),
                new SocialInsuranceType(name: "失业保险", cityName: "上海", baseLower: 7460, baseUpper: 37302, employerRatio: 0.005, employeeRatio: 0.005),
                new SocialInsuranceType(name: "工伤保险", cityName: "上海", baseLower: 7460, baseUpper: 37302, employerRatio: 0.0016, employeeRatio: 0)
        ]
        def shHousingFund = new HousingFund(cityName: "上海", baseLower: 2690, baseUpper: 37302, employerRatio: 0.12, employeeRatio: 0.12)
        def shDeductionList = [new TaxDeduction(id: 2, name: "3岁以下婴幼儿照护", amount: 1000, description: "专项附加扣除"),
                               new TaxDeduction(id: 4, name: "住房贷款利息", amount: 1000, description: "专项附加扣除")]

        cityRepository.findByName("上海") >> shCity
        taxDeductionRepository.findAllById([2, 4]) >> shDeductionList
        socialInsuranceTypeRepository.findByCityName("上海") >> shInsuranceList
        housingFundRepository.findFirstByCityName("上海") >> shHousingFund
        def shRequest = new SalaryRequest(preTaxSalary: 43000, cityName: "上海", deductionIds: [2, 4])
        def shSalary = salaryService.calculateSalary(shRequest)

        expect:
        shSalary.monthlySalaries.size() == 12
        shSalary.monthlySalaries[1].preTaxSalary == 43000
        shSalary.monthlySalaries[1].afterTaxSalary < 33779
        shSalary.monthlySalaries[1].taxAmount >= 828
        shSalary.monthlySalaries[12].afterTaxSalary < 27706
        shSalary.monthlySalaries[12].taxAmount >= shSalary.monthlySalaries[1].taxAmount
    }

    def "CalculateSalary for Guangzhou"() {
        given: "Mock data for Guangzhou"
        def gzCity = new City(id: 2, name: "广州", baseSocialSecurity: 2500, baseHousingFund: 39828)
        def gzInsuranceList = [
                new SocialInsuranceType(name: "养老保险", cityName: "广州", baseLower: 5500, baseUpper: 27501, employerRatio: 0.16, employeeRatio: 0.08),
                new SocialInsuranceType(name: "医疗生育保险", cityName: "广州", baseLower: 6236, baseUpper: 31179, employerRatio: 0.0535, employeeRatio: 0.02),
                new SocialInsuranceType(name: "失业保险", cityName: "广州", baseLower: 2300, baseUpper: 39579, employerRatio: 0.008, employeeRatio: 0.002),
                new SocialInsuranceType(name: "工伤保险", cityName: "广州", baseLower: 2300, baseUpper: 39579, employerRatio: 0.004, employeeRatio: 0)
        ]
        def gzHousingFund = new HousingFund(cityName: "广州", baseLower: 2100, baseUpper: 39828, employerRatio: 0.08, employeeRatio: 0.12)
        def gzDeductionList = [new TaxDeduction(id: 2, name: "3岁以下婴幼儿照护", amount: 1000, description: "专项附加扣除"),
                               new TaxDeduction(id: 5, name: "住房租金", amount: 1500, description: "专项附加扣除")]

        cityRepository.findByName("广州") >> gzCity
        taxDeductionRepository.findAllById([2,5]) >> gzDeductionList
        socialInsuranceTypeRepository.findByCityName("广州") >> gzInsuranceList
        housingFundRepository.findFirstByCityName("广州") >> gzHousingFund
        def gzRequest = new SalaryRequest(preTaxSalary: 45000, cityName: "广州", deductionIds: [2,5])
        def gzSalary = salaryService.calculateSalary(gzRequest)

        expect:
        gzSalary.monthlySalaries.size() == 12
        gzSalary.monthlySalaries[1].preTaxSalary == 45000
        gzSalary.monthlySalaries[1].afterTaxSalary < 36424
        gzSalary.monthlySalaries[1].taxAmount >= 894
        gzSalary.monthlySalaries[12].afterTaxSalary < 29864
        gzSalary.monthlySalaries[12].taxAmount >= gzSalary.monthlySalaries[1].taxAmount
    }
}
