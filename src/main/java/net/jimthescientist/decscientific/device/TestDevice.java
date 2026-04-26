package net.jimthescientist.decscientific.device;

import org.reflections.Reflections;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;


public abstract class TestDevice {
    protected interface MeasurementAction {
        String getName();
        double getMeasurement();
    }

    protected interface SetAction {
        String getName();

    }

    public abstract String uniqueIdentifier();

    public abstract String getDeviceName();
    private ArrayList<Supplier<MeasurementAction>> measurementActionList = new ArrayList<>();
    private ArrayList<Supplier<SetAction>> setActionList = new ArrayList<>();

    protected void registerMeasurementAction(Supplier<MeasurementAction> action) {
        measurementActionList.add(action);
    }

    protected void registerSetAction(Supplier<SetAction> action) {
        setActionList.add(action);
    }



}
