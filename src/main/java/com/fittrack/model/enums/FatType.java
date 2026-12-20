package com.fittrack.model.enums;

public enum FatType implements Nutrient{
    SATURATED("g"),
    MONOUNSATURATED("g"),
    POLYUNSATURATED("g"),
    TRANS("g"),

    OMEGA_3_TOTAL("g"),
    ALA("g"),
    EPA("g"),
    DPA("g"),
    DHA("g"),

    OMEGA_6_TOTAL("g"),
    LINOLEIC_ACID("g"),
    ARACHIDONIC_ACID("g"),

    CHOLESTEROL("mg");

    private final String unit;

    FatType(String unit) {
        this.unit = unit;
    }

    @Override
    public String getUnit() {
        return unit;
    }



}