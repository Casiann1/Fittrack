package com.fittrack.model.enums;

public enum Micronutrient implements Nutrient {

    VITAMIN_A("µg"),
    VITAMIN_B1("mg"),  // Thiamin
    VITAMIN_B2("mg"),  // Riboflavin
    VITAMIN_B3("mg"),  // Niacin
    VITAMIN_B5("mg"),  // Pantothenic Acid
    VITAMIN_B6("mg"),
    VITAMIN_B7("µg"),  // Biotin
    VITAMIN_B9("µg"),  // Folate
    VITAMIN_B12("µg"),
    CHOLINE("mg"),
    VITAMIN_C("mg"),
    VITAMIN_D("µg"),
    VITAMIN_E("mg"),
    VITAMIN_K("µg"),

    CALCIUM("mg"),
    CHLORIDE("mg"),
    CHROMIUM("µg"),
    COPPER("mg"),
    FLUORINE("mg"),
    IODINE("µg"),
    IRON("mg"),
    MAGNESIUM("mg"),
    MANGANESE("mg"),
    MOLYBDENUM("µg"),
    PHOSPHORUS("mg"),
    POTASSIUM("mg"),
    SELENIUM("µg"),
    SODIUM("mg"),
    SULFUR("mg"),
    ZINC("mg");

    private final String unit;

    Micronutrient(String unit) {
        this.unit = unit;
    }

    @Override
    public String getUnit() {
        return unit;
    }
}
