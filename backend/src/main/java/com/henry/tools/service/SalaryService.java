package com.henry.tools.service;

import com.henry.tools.entity.City;
import com.henry.tools.entity.TaxDeduction;
import com.henry.tools.entity.SocialInsuranceType;
import com.henry.tools.entity.HousingFund;
import com.henry.tools.model.Insurance;
import com.henry.tools.model.MonthlySalary;
import com.henry.tools.model.Salary;
import com.henry.tools.model.SalaryRequest;
import com.henry.tools.repository.CityRepository;
import com.henry.tools.repository.TaxDeductionRepository;
import com.henry.tools.repository.SocialInsuranceTypeRepository;
import com.henry.tools.repository.HousingFundRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SalaryService {

    // 个税起征点
    private static final double PERSONAL_TAX_THRESHOLD = 5000;

    private final CityRepository cityRepository;
    private final TaxDeductionRepository taxDeductionRepository;
    private final SocialInsuranceTypeRepository socialInsuranceTypeRepository;
    private final HousingFundRepository housingFundRepository;

    public SalaryService(CityRepository cityRepository, TaxDeductionRepository taxDeductionRepository, SocialInsuranceTypeRepository socialInsuranceTypeRepository, HousingFundRepository housingFundRepository) {
        this.cityRepository = cityRepository;
        this.taxDeductionRepository = taxDeductionRepository;
        this.socialInsuranceTypeRepository = socialInsuranceTypeRepository;
        this.housingFundRepository = housingFundRepository;
    }

    public Salary calculateSalary(SalaryRequest request) {
        City city = cityRepository.findByName(request.getCityName());
        if (city == null) {
            throw new IllegalArgumentException("城市不存在");
        }
        List<TaxDeduction> deductions = taxDeductionRepository.findAllById(request.getDeductionIds());
        double totalDeduction = deductions.stream().mapToDouble(TaxDeduction::getAmount).sum();

        List<SocialInsuranceType> insurances = socialInsuranceTypeRepository.findByCityName(request.getCityName());
        Insurance insuranceEmployer = new Insurance();
        Insurance insuranceEmployee = new Insurance();
        insurances.forEach(insurance -> {
            double base = clamp(request.getPreTaxSalary(), insurance.getBaseLower(), insurance.getBaseUpper());
            String insuranceName = insurance.getName();
            switch (insuranceName) {
                case "养老保险" -> {
                    insuranceEmployer.setPensionInsurance(insurance.getEmployerRatio() * base);
                    insuranceEmployee.setPensionInsurance(insurance.getEmployeeRatio() * base);
                }
                case "医疗生育保险" -> {
                    insuranceEmployer.setMedicalInsurance(insurance.getEmployerRatio() * base);
                    insuranceEmployee.setMedicalInsurance(insurance.getEmployeeRatio() * base);
                }
                case "失业保险" -> {
                    insuranceEmployer.setUnemploymentInsurance(insurance.getEmployerRatio() * base);
                    insuranceEmployee.setUnemploymentInsurance(insurance.getEmployeeRatio() * base);
                }
                case "工伤保险" -> {
                    insuranceEmployer.setInjuryInsurance(insurance.getEmployerRatio() * base);
                    insuranceEmployee.setInjuryInsurance(0);
                }
                default -> throw new IllegalStateException("Unexpected value: " + insuranceName);
            }
        });


        HousingFund housingFund = housingFundRepository.findFirstByCityName(request.getCityName());
        double housingFundBase = housingFund != null ? clamp(request.getPreTaxSalary(), housingFund.getBaseLower(), housingFund.getBaseUpper()) : 0;
        double housingFundPersonal = housingFund != null ? housingFund.getEmployeeRatio() * housingFundBase : 0;
        double housingFundCompany = housingFund != null ? housingFund.getEmployerRatio() * housingFundBase : 0;


        double preTaxSalary = request.getPreTaxSalary();
        double monthlyDeduction = totalDeduction;
        double monthlySocialSecurity = insuranceEmployee.getTotal() + housingFundPersonal;
        double taxableIncome = calculateTaxableIncome(preTaxSalary, monthlySocialSecurity, monthlyDeduction);

        Salary salary = new Salary();
        Map<Integer, MonthlySalary> monthlySalaryMap = new HashMap<>();
        double totalTaxableIncome = 0;
        double totalPaidTax = 0;
        for(int i=1;i<=12;i++) {
            totalTaxableIncome += taxableIncome;
            double taxAmount = getTaxAmount(totalTaxableIncome);
            System.out.println("total:" + taxAmount);
            System.out.println("paied:" + totalPaidTax);
            double taxNeedToPay = taxAmount - totalPaidTax;
            double afterTaxSalary = preTaxSalary - monthlySocialSecurity - taxNeedToPay;
            MonthlySalary monthlySalary = new MonthlySalary();
            monthlySalary.setPreTaxSalary(preTaxSalary);
            monthlySalary.setAfterTaxSalary(afterTaxSalary);
            monthlySalary.setInsuranceEmployee(insuranceEmployee);
            monthlySalary.setInsuranceEmployer(insuranceEmployer);
            monthlySalary.setTaxTotalAmount(taxNeedToPay);
            monthlySalary.setHousingFundEmployee(housingFundPersonal);
            monthlySalary.setHousingFundEmployer(housingFundCompany);
            salary.getMonthlySalaryMap().put(i,monthlySalary);
            totalPaidTax += taxNeedToPay;
        }
        return salary;
    }

    private double clamp(double salary, double lower, double upper) {
        return Math.max(lower, Math.min(salary, upper));
    }

    /**
     * 计算应纳税所得额
     */
    private static double calculateTaxableIncome(double salary, double totalInsurance, double specialDeduction) {
        // 应纳税所得额 = 工资收入金额 - 各项社会保险费 - 起征点 - 专项附加扣除
        double taxableIncome = salary - totalInsurance - PERSONAL_TAX_THRESHOLD - specialDeduction;
        return Math.max(taxableIncome, 0); // 不应为负数
    }
    private double getTaxAmount(double taxableIncome) {
        if (taxableIncome <= 36000) return new TaxRateInfo(0.03, 0).getTaxAmount(taxableIncome);
        else if (taxableIncome <= 144000) return new TaxRateInfo(0.1, 2520).getTaxAmount(taxableIncome-36000);
        else if (taxableIncome <= 300000) return new TaxRateInfo(0.2, 16920).getTaxAmount(taxableIncome-144000);
        else if (taxableIncome <= 420000) return new TaxRateInfo(0.25, 31920).getTaxAmount(taxableIncome-300000);
        else if (taxableIncome <= 660000) return new TaxRateInfo(0.3, 52920).getTaxAmount(taxableIncome-420000);
        else if (taxableIncome <= 960000) return new TaxRateInfo(0.35, 85920).getTaxAmount(taxableIncome-660000);
        else return new TaxRateInfo(0.45, 181920).getTaxAmount(taxableIncome-960000);
    }

    private static class TaxRateInfo {
        double rate;
        int quickDeduction;
        TaxRateInfo(double rate, int quickDeduction) {
            this.rate = rate;
            this.quickDeduction = quickDeduction;
        }
        public double getTaxAmount(double taxableIncome) {
            return taxableIncome * rate + quickDeduction;
        }
    }
}

