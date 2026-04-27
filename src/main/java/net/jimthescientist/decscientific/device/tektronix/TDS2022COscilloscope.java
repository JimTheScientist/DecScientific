package net.jimthescientist.decscientific.device.tektronix;

import net.jimthescientist.decscientific.DecScientific;
import net.jimthescientist.decscientific.device.TestDevice;
import xyz.froud.jvisa.JVisaException;
import xyz.froud.jvisa.JVisaInstrument;
import xyz.froud.jvisa.JVisaResourceManager;

import java.util.ArrayList;

public class TDS2022COscilloscope extends TestDevice {
    class MeasureChannelAmplitude extends MeasurementAction {
        private int channel;
        public MeasureChannelAmplitude(int channel) {
            this.channel = channel;
        }
        @Override
        public String getName() {
            return "Get Channel " + this.channel + " Amplitude";
        }

        @Override
        public double getMeasurement() {
            double value = 0;
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            try {
                String raw = inst.queryString("MEASUrement:MEAS" + channel + ":VALue?");
                System.out.println(raw);
                value = Double.parseDouble(raw);
            } catch (JVisaException e) {
                throw new RuntimeException(e);
            }
            return value;
        }
    }

    class MeasureChannelFrequency extends MeasurementAction {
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
    private JVisaInstrument inst;
    private String identifier;
    private String uniqueIDN;
    public TDS2022COscilloscope(String identifier) throws JVisaException {
        this.identifier = identifier;

        JVisaInstrument inst = rm.openInstrument(identifier);
        inst.write("*IDN?\n");
        String idn = inst.readString();
        this.uniqueIDN = idn;
        System.out.println(identifier + " -> " + idn);

        inst.write(":MEASUrement:MEAS1:SOUrce CH1");
        inst.write(":MEASUrement:MEAS1:TYPe AMPlitude");
        inst.write(":MEASUrement:MEAS2:SOUrce CH1");
        inst.write(":MEASUrement:MEAS2:TYPe FREQuency");
        inst.queryString("*OPC?");

        inst.close();

        registerMeasurementAction(() -> new MeasureChannelAmplitude(1));
        registerMeasurementAction(() -> new MeasureChannelAmplitude(2));

        registerMeasurementAction(() -> new MeasureChannelFrequency(1));
        registerMeasurementAction(() -> new MeasureChannelFrequency(2));

        DecScientific.registerDevice(this);
    }

    @Override
    public void onStartMeasurements() {
        try {
            this.inst = rm.openInstrument(this.identifier);
        } catch (JVisaException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onEndMeasurements() {
        try {
            this.inst.close();
        } catch (JVisaException e) {
            throw new RuntimeException(e);
        }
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
