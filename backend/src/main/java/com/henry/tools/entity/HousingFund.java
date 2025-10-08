package com.henry.tools.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "housing_fund")
@Getter
@Setter
public class HousingFund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String cityName;
    private double baseLower;
    private double baseUpper;
    private double employerRatio;
    private double employeeRatio;
}
