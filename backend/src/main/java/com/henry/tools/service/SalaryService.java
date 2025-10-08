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

import java.util.List;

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

        InsuranceRecord insuranceRecord = getInsuranceRecord(request);

        HousingFundRecord housingFundRecord = getHousingFund(request);

        double preTaxSalary = request.getPreTaxSalary();
        double monthlySocialSecurity = insuranceRecord.insuranceEmployee().getTotal() + housingFundRecord.housingFundPersonal();
        double taxableIncome = calculateTaxableIncome(preTaxSalary, monthlySocialSecurity, totalDeduction);

        Salary salary = new Salary();
        populateMonthlySalary(taxableIncome, preTaxSalary, monthlySocialSecurity, insuranceRecord, housingFundRecord, salary);
        populateAnnualBonus(request, salary);
        return salary;
    }

    private static void populateAnnualBonus(SalaryRequest request, Salary salary) {
        salary.setAnnualBonus(request.getAnnualBonus());
        double bonusTax = calculateBonusTaxSeparately(request.getAnnualBonus());
        salary.setAnnualBonusAfterTax(request.getAnnualBonus() - bonusTax);
    }

    private void populateMonthlySalary(double taxableIncome, double preTaxSalary, double monthlySocialSecurity, InsuranceRecord insuranceRecord, HousingFundRecord housingFundRecord, Salary salary) {
        double totalTaxableIncome = 0;
        double totalPaidTax = 0;
        for(int i=1;i<=12;i++) {
            totalTaxableIncome += taxableIncome;
            double taxAmount = getTaxAmount(totalTaxableIncome);
            double taxNeedToPay = taxAmount - totalPaidTax;
            totalPaidTax += taxNeedToPay;
            System.out.println(String.format("current paid: %.2f, total: %.2f, total paid: %.2f", taxNeedToPay, taxAmount, totalPaidTax));
            double afterTaxSalary = preTaxSalary - monthlySocialSecurity - taxNeedToPay;
            MonthlySalary monthlySalary = new MonthlySalary();
            monthlySalary.setMonth(i);
            monthlySalary.setPreTaxSalary(preTaxSalary);
            monthlySalary.setAfterTaxSalary(afterTaxSalary);
            monthlySalary.setInsuranceEmployee(insuranceRecord.insuranceEmployee());
            monthlySalary.setInsuranceEmployer(insuranceRecord.insuranceEmployer());
            monthlySalary.setTaxAmount(taxNeedToPay);
            monthlySalary.setHousingFundEmployee(housingFundRecord.housingFundPersonal());
            monthlySalary.setHousingFundEmployer(housingFundRecord.housingFundCompany());
            salary.getMonthlySalaries().add(monthlySalary);
        }
    }

    private InsuranceRecord getInsuranceRecord(SalaryRequest request) {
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
        InsuranceRecord insuranceRecord = new InsuranceRecord(insuranceEmployer, insuranceEmployee);
        return insuranceRecord;
    }

    private record InsuranceRecord(Insurance insuranceEmployer, Insurance insuranceEmployee) {
    }

    private HousingFundRecord getHousingFund(SalaryRequest request) {
        HousingFund housingFund = housingFundRepository.findFirstByCityName(request.getCityName());
        double housingFundPercentageEmployee = request.getHousingFundPercentageEmployee() > 0 ? request.getHousingFundPercentageEmployee() : (housingFund != null ? housingFund.getEmployeeRatio() : 0);
        double housingFundPercentageEmployer = request.getHousingFundPercentageEmployer() > 0 ? request.getHousingFundPercentageEmployer() : (housingFund != null ? housingFund.getEmployerRatio() : 0);
        double housingFundBase = housingFund != null ? clamp(request.getPreTaxSalary(), housingFund.getBaseLower(), housingFund.getBaseUpper()) : 0;
        double housingFundPersonal = housingFund != null ? housingFundPercentageEmployee * housingFundBase : 0;
        double housingFundCompany = housingFund != null ? housingFundPercentageEmployer * housingFundBase : 0;
        HousingFundRecord housingFundRecord = new HousingFundRecord(housingFundPersonal, housingFundCompany);
        return housingFundRecord;
    }

    private record HousingFundRecord(double housingFundPersonal, double housingFundCompany) {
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
        double tax;
        if (taxableIncome <= 36000) {
            tax = taxableIncome * 0.03;
        } else if (taxableIncome <= 144000) {
            tax = taxableIncome * 0.10 - 2520;
        } else if (taxableIncome <= 300000) {
            tax = taxableIncome * 0.20 - 16920;
        } else if (taxableIncome <= 420000) {
            tax = taxableIncome * 0.25 - 31920;
        } else if (taxableIncome <= 660000) {
            tax = taxableIncome * 0.30 - 52920;
        } else if (taxableIncome <= 960000) {
            tax = taxableIncome * 0.35 - 85920;
        } else {
            tax = taxableIncome * 0.45 - 181920;
        }

        return Math.max(tax, 0);
    }

    // 年终奖单独计税
    public static double calculateBonusTaxSeparately(double bonus) {
        // 将年终奖除以12，确定适用税率
        double monthlyAmount = bonus / 12;

        double taxRate;
        double quickDeduction;

        if (monthlyAmount <= 3000) {
            taxRate = 0.03;
            quickDeduction = 0;
        } else if (monthlyAmount <= 12000) {
            taxRate = 0.10;
            quickDeduction = 210;
        } else if (monthlyAmount <= 25000) {
            taxRate = 0.20;
            quickDeduction = 1410;
        } else if (monthlyAmount <= 35000) {
            taxRate = 0.25;
            quickDeduction = 2660;
        } else if (monthlyAmount <= 55000) {
            taxRate = 0.30;
            quickDeduction = 4410;
        } else if (monthlyAmount <= 80000) {
            taxRate = 0.35;
            quickDeduction = 7160;
        } else {
            taxRate = 0.45;
            quickDeduction = 15160;
        }

        return bonus * taxRate - quickDeduction;
    }
}

