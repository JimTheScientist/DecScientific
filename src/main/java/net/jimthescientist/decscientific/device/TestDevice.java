package net.jimthescientist.decscientific.device;

import java.util.ArrayList;
import java.util.function.Supplier;


public abstract class TestDevice {
    public abstract class MeasurementAction {
        public TestDevice parentDevice = TestDevice.this;
        public abstract String getName();
        public abstract double getMeasurement();
    }

    public abstract class SetAction {
        public TestDevice parentDevice = TestDevice.this;
        public abstract String getName();

        public abstract void setMeasurement(double value);

    }

    /**
     * onStartMeasurements() will execute when measurements start.
     * If using VISA, this is a good place to connect to the instrument.
     */
    public abstract void onStartMeasurements();

    /**
     * onEndMeasurements() will execute when measurements end.
     * If using VISA, this is a good place to close the instrument.
     */
    public abstract void onEndMeasurements();
    public abstract String getUniqueIdentifier();

    public abstract String getDeviceName();
    private ArrayList<Supplier<MeasurementAction>> measurementActionList = new ArrayList<>();
    private ArrayList<Supplier<SetAction>> setActionList = new ArrayList<>();

    public ArrayList<Supplier<MeasurementAction>> getMeasurementActionList() {
        return new ArrayList<>(measurementActionList);
    }

    public ArrayList<Supplier<SetAction>> getSetActionList() {
        return new ArrayList<>(setActionList);
    }

    protected void registerMeasurementAction(Supplier<MeasurementAction> action) {
        measurementActionList.add(action);
    }

    protected void registerSetAction(Supplier<SetAction> action) {
        setActionList.add(action);
    }



}
