package net.jimthescientist.decscientific.device.siglent;

import net.jimthescientist.decscientific.DecScientific;
import net.jimthescientist.decscientific.device.TestDevice;
import xyz.froud.jvisa.JVisaException;
import xyz.froud.jvisa.JVisaInstrument;
import xyz.froud.jvisa.JVisaResourceManager;

import java.util.ArrayList;

public class SDG1032XPlus extends TestDevice {
    class MeasureChannelAmplitude implements MeasurementAction {
        private int channel;
        public MeasureChannelAmplitude(int channel) {
            this.channel = channel;
        }
        @Override
        public String getName() {
            return "Channel " + this.channel + ": Amplitude";
        }

        @Override
        public double getMeasurement() {
            return 0;
        }
    }

    private String identifier;
    private String uniqueIDN;
    public SDG1032XPlus(String identifier) throws JVisaException {
        this.identifier = identifier;

        JVisaInstrument inst = rm.openInstrument(identifier);
        inst.write("*IDN?\n");
        String idn = inst.readString();
        this.uniqueIDN = idn;
        System.out.println(identifier + " -> " + idn);
        inst.close();

        registerMeasurementAction(() -> new MeasureChannelAmplitude(1));
        registerMeasurementAction(() -> new MeasureChannelAmplitude(2));

        DecScientific.registerDevice(this);
    }

    @Override
    public String getUniqueIdentifier() {
        return uniqueIDN;
    }

    @Override
    public String getDeviceName() {
        return "SDG 1032X Plus";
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
        System.out.println("Scanning for SDG 1032X Plus Function Generators");
        try {
            String[] resources = rm.findResources("USB?*0xF4EC::0x1103?*INSTR");
            for (String resource : resources) {
                new SDG1032XPlus(resource);
            }
        } catch (JVisaException e) {
            System.out.println("Unable to find SDG Devices");
        }
    }

}
