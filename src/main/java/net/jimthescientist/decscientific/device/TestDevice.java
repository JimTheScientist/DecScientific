package net.jimthescientist.decscientific.device;

import java.util.ArrayList;
import java.util.function.Supplier;


public abstract class TestDevice {
    public interface MeasurementAction {
        String getName();
        double getMeasurement();
    }

    public interface SetAction {
        String getName();

        void setMeasurement(double value);

    }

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
