package com.first.PediaMetrics;

public class SearchResult {

    private String name;
    private String dosage;
    private String MediType;
    private String MediGr;  // Field for medicine ingredients
    private String Manufr;  // Field for manufacturer

    // Fields for calculation
    private String calculatorType;  // Type of calculation (e.g., weight-based or age-based)
    private double constValue;  // Constant value for the calculation
    private String resultType;  // Unit for the result (e.g., ml or mg)
    private String indication;  // indication about that medicine

    // Updated constructor to include calculation fields
    public SearchResult(String name, String dosage, String MediType, String MediGr, String Manufr, String calculatorType, double constValue, String resultType, String indication) {
        this.name = name;
        this.dosage = dosage;
        this.MediType = MediType;
        this.MediGr = MediGr;
        this.Manufr = Manufr;
        this.calculatorType = calculatorType;
        this.constValue = constValue;
        this.resultType = resultType;
        this.indication = indication;
    }

    public String getName() {
        return name;
    }

    public String getDosage() {
        return dosage;
    }

    public String getMediType() {
        return MediType;
    }

    // Getter for medicine ingredients
    public String getMediGr() {
        return MediGr;
    }

    // Getter for manufacturer
    public String getManufr() {
        return Manufr;
    }

    // Getter for calculator type
    public String getCalculatorType() {
        return calculatorType;
    }

    // Getter for constant value used in calculation
    public double getConstValue() {
        return constValue;
    }

    // Getter for result type (unit for the result)
    public String getResultType() {
        return resultType;
    }
    public String getIndication() {
        return indication;
    }
}
