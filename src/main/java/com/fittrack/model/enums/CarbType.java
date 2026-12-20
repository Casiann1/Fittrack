package com.fittrack.model.enums;

public enum CarbType implements Nutrient {

    TOTAL_SUGARS("g", "group"),
    ADDED_SUGARS("g", "group"),

    GLUCOSE("g", "monosaccharide"),
    FRUCTOSE("g", "monosaccharide"),
    GALACTOSE("g", "monosaccharide"),

    SUCROSE("g", "disaccharide"),
    LACTOSE("g", "disaccharide"),
    MALTOSE("g", "disaccharide"),

    STARCH("g", "polysaccharide"),
    FIBER_TOTAL("g", "fiber"),
    FIBER_SOLUBLE("g", "fiber"),
    FIBER_INSOLUBLE("g", "fiber");


    private final String unit;
    private final String category;

    CarbType(String unit, String category) {
        this.unit = unit;
        this.category = category;
    }

    @Override
    public String getUnit() {
        return unit;
    }

    public String getCategory() {
        return category;
    }
}