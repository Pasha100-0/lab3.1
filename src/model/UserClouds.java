package model;

public class UserClouds extends Clouds {
    public UserClouds(String name, double basePrice, int type) {
        super(name, basePrice, type);
    }

    public UserClouds(String name, double basePrice, int type, int frequency) {
        super(name, basePrice, type, frequency);
    }

    @Override
    public double calculatePrice() {
        return getBasePrice() * getCoeff(getType()) * getFrequency() + optionsCost();
    }
}