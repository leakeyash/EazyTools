package com.henry.tools.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "social_insurance_type")
@Setter
@Getter
public class SocialInsuranceType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String cityName;
    private double baseLower;
    private double baseUpper;
    private double employerRatio;
    private double employeeRatio;
    // getters and setters
}

