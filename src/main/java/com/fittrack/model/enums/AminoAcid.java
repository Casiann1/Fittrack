package com.fittrack.model.enums;

public enum AminoAcid implements Nutrient{

    HISTIDINE("g", true),
    ISOLEUCINE("g", true),
    LEUCINE("g", true),
    LYSINE("g", true),
    METHIONINE("g", true),
    PHENYLALANINE("g", true),
    THREONINE("g", true),
    TRYPTOPHAN("g", true),
    VALINE("g", true),

    ALANINE("g", false),
    ARGININE("g", false),
    ASPARTIC_ACID("g", false),
    CYSTINE("g", false),
    GLUTAMIC_ACID("g", false),
    GLYCINE("g", false),
    PROLINE("g", false),
    SERINE("g", false),
    TYROSINE("g", false);

    private final String unit;
    private final boolean essential;


    AminoAcid(String unit, boolean essential) {
        this.unit = unit;
        this.essential = essential;
    }

    @Override
    public String getUnit() {
        return unit;
    }

    public boolean isEssential() {
        return essential;
    }

    public boolean isBcaa() {
        return this == LEUCINE || this == ISOLEUCINE || this == VALINE;
    }
}