package com.henry.tools.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class Insurance {
    private double pensionInsurance;
    private double medicalInsurance;
    private double unemploymentInsurance;
    private double injuryInsurance;

    public double getTotal() {
        return pensionInsurance+medicalInsurance+unemploymentInsurance+injuryInsurance;
    }
}
