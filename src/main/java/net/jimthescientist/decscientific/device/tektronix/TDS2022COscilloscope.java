package net.jimthescientist.decscientific.device.tektronix;

import net.jimthescientist.decscientific.DecScientific;
import net.jimthescientist.decscientific.device.TestDevice;
import xyz.froud.jvisa.JVisaException;
import xyz.froud.jvisa.JVisaInstrument;
import xyz.froud.jvisa.JVisaResourceManager;

import java.util.ArrayList;

public class TDS2022COscilloscope extends TestDevice {
    class MeasureChannelAmplitude implements MeasurementAction {
        private int channel;
        public MeasureChannelAmplitude(int channel) {
            this.channel = channel;
        }
        @Override
        public String getName() {
            return "Channel " + this.channel + " Amplitude";
        }

        @Override
        public double getMeasurement() {
            return 0;
        }
    }

    class MeasureChannelFrequency implements MeasurementAction {
        private final int channel;
        public MeasureChannelFrequency(int channel) {
            this.channel = channel;
        }
        @Override
        public String getName() {
            return "Get Channel " + this.channel + " Frequency";
        }

        @Override
        public double getMeasurement() {
            return 0;
        }
    }

    private String identifier;
    private String uniqueIDN;
    public TDS2022COscilloscope(String identifier) throws JVisaException {
        this.identifier = identifier;

        JVisaInstrument inst = rm.openInstrument(identifier);
        inst.write("*IDN?\n");
        String idn = inst.readString();
        this.uniqueIDN = idn;
        System.out.println(identifier + " -> " + idn);
        inst.close();

        registerMeasurementAction(() -> new MeasureChannelAmplitude(1));
        registerMeasurementAction(() -> new MeasureChannelAmplitude(2));

        registerMeasurementAction(() -> new MeasureChannelFrequency(1));
        registerMeasurementAction(() -> new MeasureChannelFrequency(2));

        DecScientific.registerDevice(this);
    }

    @Override
    public String getUniqueIdentifier() {
        return uniqueIDN;
    }

    @Override
    public String getDeviceName() {
        return "TDS 2022C";
    }
    static JVisaResourceManager rm;

    static {
        try {
            rm = new JVisaResourceManager();
        } catch (JVisaException e) {
            throw new RuntimeException(e);
        }
        scanForDevices();
    }

    static void scanForDevices() {
        System.out.println("Scanning for TDS 2022C Oscilloscopes");
        try {
            String[] resources = rm.findResources("USB?*0x0699::0x03A5?*INSTR");
            for (String resource : resources) {
                new TDS2022COscilloscope(resource);
            }
        } catch (JVisaException e) {
            System.out.println("Unable to find TDS Devices");
        }
    }

}
