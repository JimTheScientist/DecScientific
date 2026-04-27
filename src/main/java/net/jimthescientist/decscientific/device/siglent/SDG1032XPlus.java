package net.jimthescientist.decscientific.device.siglent;

import net.jimthescientist.decscientific.DecScientific;
import net.jimthescientist.decscientific.device.TestDevice;
import xyz.froud.jvisa.JVisaException;
import xyz.froud.jvisa.JVisaInstrument;
import xyz.froud.jvisa.JVisaResourceManager;

public class SDG1032XPlus extends TestDevice {

    class SetChannelFrequency extends SetAction {
        private final int channel;
        public SetChannelFrequency(int channel) {
            this.channel = channel;
        }
        @Override
        public String getName() {
            return "Set Channel " + channel + " Frequency";
        }

        @Override
        public void setMeasurement(double value) {
            try {
                inst.write("C" + channel + ":BSWV FRQ,"+value);
            } catch (JVisaException e) {
                throw new RuntimeException(e);
            }
        }
    }

    class SetChannelAmplitude extends SetAction {
        private final int channel;
        public SetChannelAmplitude(int channel) {
            this.channel = channel;
        }
        @Override
        public String getName() {
            return "Set Channel " + channel + " Amplitude";
        }

        @Override
        public void setMeasurement(double value) {
            try {
                inst.write("C" + channel + ":BSWV WVTP,SINE,AMP,"+value);
            } catch (JVisaException e) {
                throw new RuntimeException(e);
            }
        }
    }
    private JVisaInstrument inst;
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

        registerSetAction(() -> new SetChannelFrequency(1));
        registerSetAction(() -> new SetChannelFrequency(2));

        registerSetAction(() -> new SetChannelAmplitude(1));
        registerSetAction(() -> new SetChannelAmplitude(2));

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
