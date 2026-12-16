package model;

public class CorpClouds extends Clouds {
    public CorpClouds(String name, double basePrice, int type) {
        super(name, basePrice, type);
    }

    @Override
    public double calculatePrice() {
        return getBasePrice() * getCoeff(getType()) * 10 + optionsCost();
    }

    @Override
    public double calculateBillingPrice() {
        return calculatePrice();
    }
}