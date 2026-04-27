package net.jimthescientist.decscientific.device;

import net.jimthescientist.decscientific.DecScientific;

public class EquationDevice extends TestDevice{
    private double independentVariable;
    class SetIndependent extends SetAction {

        @Override
        public String getName() {
            return "Set Independent Variable";
        }

        @Override
        public void setMeasurement(double value) {
            independentVariable = value;
        }
    }

    class GetDependent extends MeasurementAction {

        @Override
        public String getName() {
            return "Get Dependent Variable";
        }

        @Override
        public double getMeasurement() {
            return Math.pow(independentVariable, 2);
        }
    }

    public EquationDevice() {
        registerSetAction(SetIndependent::new);
        registerMeasurementAction(GetDependent::new);
        DecScientific.registerDevice(this);
    }

    @Override
    public void onStartMeasurements() {

    }

    @Override
    public void onEndMeasurements() {

    }

    @Override
    public String getUniqueIdentifier() {
        return "";
    }

    @Override
    public String getDeviceName() {
        return "Equation";
    }

    static {
        new EquationDevice();
    }
}
