package net.jimthescientist.decscientific;

import net.jimthescientist.decscientific.device.TestDevice;
import net.jimthescientist.decscientific.gui.MainWindow;
import org.reflections.Reflections;

import java.util.ArrayList;
import java.util.ServiceLoader;
import java.util.Set;

/**
 * DecScientific
 *
 * DecScientific is the Decent Scientific software for controlling scientific test and measurement devices.
 */
public class DecScientific {
    public static ArrayList<TestDevice> deviceList = new ArrayList<TestDevice>();

    public static void main(String[] args) {

        System.out.println("Welcome to DecScientific");
        findDevices();
        for (TestDevice device : deviceList) {
            System.out.println("Loaded: " + device.getDeviceName());
        }

        new MainWindow();


    }

    static public void registerDevice(TestDevice device) {
        DecScientific.deviceList.add(device);
    }

    static void findDevices() {
        Reflections reflections = new Reflections("net.jimthescientist.decscientific.device");
        Set<Class<? extends TestDevice>> subclasses = reflections.getSubTypesOf(TestDevice.class);

        for (Class<? extends TestDevice> clazz : subclasses) {
            System.out.println(clazz.getName());
            try {
                Class.forName(clazz.getName());
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(e);
            }
        }
    }
}