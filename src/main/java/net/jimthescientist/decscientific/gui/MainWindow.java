package net.jimthescientist.decscientific.gui;

import net.jimthescientist.decscientific.DecScientific;
import net.jimthescientist.decscientific.device.TestDevice;
import net.jimthescientist.decscientific.device.TestDevice.MeasurementAction;
import net.jimthescientist.decscientific.device.TestDevice.SetAction;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MainWindow {

    private Supplier<SetAction> selectedIndependent;
    private Supplier<MeasurementAction> selectedDependent;

    public MainWindow() {
        JFrame frame = new JFrame();
        JPanel setupPanel = new JPanel();
        setupPanel.setLayout(new BoxLayout(setupPanel, BoxLayout.Y_AXIS));

        Dimension preferredSize = new Dimension(200, 30);

        JButton independentButton = new JButton("Select Independent");
        independentButton.addActionListener(e -> {
            showTreeDialog(
                    independentButton,
                    "Select SetAction",
                    TREE_MODE.SHOW_INDEPENDENT,
                    (Supplier<SetAction> supplier) -> {
                        selectedIndependent = supplier;
                        independentButton.setText(supplier.get().getName());
                    }
            );
        });

        JButton dependentButton = new JButton("Select Dependent");
        dependentButton.addActionListener(e -> {
            showTreeDialog(
                    dependentButton,
                    "Select MeasurementAction",
                    TREE_MODE.SHOW_DEPENDENT,
                    (Supplier<MeasurementAction> supplier) -> {
                        selectedDependent = supplier;
                        dependentButton.setText(supplier.get().getName());
                    }
            );
        });

        independentButton.setPreferredSize(preferredSize);
        dependentButton.setPreferredSize(preferredSize);

        independentButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        dependentButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        setupPanel.add(independentButton);
        setupPanel.add(dependentButton);

        JRadioButton linearButton = new JRadioButton("Linear");
        JRadioButton logButton = new JRadioButton("Logarithmic");
        ButtonGroup scalingGroup = new ButtonGroup();
        scalingGroup.add(linearButton);
        scalingGroup.add(logButton);

        JPanel scalingSelectPanel = new JPanel();
        scalingSelectPanel.add(linearButton);
        scalingSelectPanel.add(logButton);

        scalingSelectPanel.setPreferredSize(preferredSize);
        setupPanel.add(scalingSelectPanel);

        JTextField minimumText = new JTextField();
        JTextField maximumText = new JTextField();
        JTextField samplesText = new JTextField();

        Dimension textFieldPreferred = new Dimension(100, 20);

        minimumText.setPreferredSize(textFieldPreferred);
        maximumText.setPreferredSize(textFieldPreferred);
        samplesText.setPreferredSize(textFieldPreferred);

        JPanel minPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        minPanel.add(new JLabel("Minimum:"));
        minPanel.add(minimumText);

        JPanel maxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        maxPanel.add(new JLabel("Maximum:"));
        maxPanel.add(maximumText);

        JPanel samplesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        samplesPanel.add(new JLabel("Samples:"));
        samplesPanel.add(samplesText);

        minPanel.setMaximumSize(preferredSize);
        maxPanel.setMaximumSize(preferredSize);
        samplesPanel.setMaximumSize(preferredSize);

        minPanel.setAlignmentY(Component.TOP_ALIGNMENT);
        maxPanel.setAlignmentY(Component.TOP_ALIGNMENT);
        samplesPanel.setAlignmentY(Component.TOP_ALIGNMENT);

        setupPanel.add(minPanel);
        setupPanel.add(maxPanel);
        setupPanel.add(samplesPanel);
        GraphPanel graphPanel = new GraphPanel();
//        graphPanel.setPreferredSize(new Dimension(400, 400));
        frame.add(graphPanel, BorderLayout.CENTER);
        JButton graphButton = new JButton("Graph");
        graphButton.addActionListener(e -> {
            SetAction setAction = selectedIndependent.get();
            setAction.parentDevice.onStartMeasurements();
            MeasurementAction measurementAction = selectedDependent.get();
            measurementAction.parentDevice.onStartMeasurements();
            double min = Double.parseDouble(minimumText.getText());
            double max = Double.parseDouble(maximumText.getText());
            int samples = Integer.parseInt(samplesText.getText());
            double[] xData = new double[samples];
            double[] yData = new double[samples];
//            int count = 0;
            double x = min;
            System.out.println("samples: "+ samples);

//            for (double x = min; x < max; x += ((max-min)/(samples))) {
            for (int count = 0; count < samples; count++) {
                xData[count] = x;
                setAction.setMeasurement(x);
                yData[count] = measurementAction.getMeasurement();
                System.out.println(x);
                x += ((max-min)/(samples));
            }
            graphPanel.setData(xData, yData);
            setAction.parentDevice.onEndMeasurements();
            measurementAction.parentDevice.onEndMeasurements();
        });

        graphButton.setPreferredSize(preferredSize);
        graphButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        setupPanel.add(graphButton);
        setupPanel.add(Box.createVerticalGlue());

        setupPanel.setPreferredSize(new Dimension(200, 400));

        frame.add(setupPanel, BorderLayout.WEST);
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);




        frame.setSize(1000, 600);
        frame.setVisible(true);
    }

    private <T> void showTreeDialog(JButton anchor, String title, TREE_MODE mode, Consumer<Supplier<T>> onSelect) {
        JDialog dialog = new JDialog();
        dialog.setTitle(title);
        dialog.setSize(300, 400);
        dialog.setLocationRelativeTo(anchor);

        JTree tree = buildDeviceTree(mode);
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }

        tree.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() != 2) return;

                DefaultMutableTreeNode node = (DefaultMutableTreeNode) tree.getLastSelectedPathComponent();
                if (node == null || !node.isLeaf()) return;

                Object userObject = node.getUserObject();
                if (userObject instanceof Supplier<?>) {
                    @SuppressWarnings("unchecked")
                    Supplier<T> supplier = (Supplier<T>) userObject;
                    onSelect.accept(supplier);
                    dialog.dispose();
                }
            }
        });
        dialog.add(new JScrollPane(tree));
        dialog.setVisible(true);
    }

    enum TREE_MODE {
        SHOW_DEPENDENT,
        SHOW_INDEPENDENT,
        SHOW_ALL
    }

    public JTree buildDeviceTree(TREE_MODE mode) {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Devices");

        for (TestDevice device : DecScientific.deviceList) {
            DefaultMutableTreeNode deviceNode = new DefaultMutableTreeNode(
                    device.getDeviceName() + " (" + device.getUniqueIdentifier() + ")"
            );

            if (mode == TREE_MODE.SHOW_ALL || mode == TREE_MODE.SHOW_DEPENDENT) {
                for (Supplier<MeasurementAction> supplier : device.getMeasurementActionList()) {
                    deviceNode.add(new DefaultMutableTreeNode(supplier)); // store supplier, not name string
                }
            }
            if (mode == TREE_MODE.SHOW_ALL || mode == TREE_MODE.SHOW_INDEPENDENT) {
                for (Supplier<SetAction> supplier : device.getSetActionList()) {
                    deviceNode.add(new DefaultMutableTreeNode(supplier)); // store supplier, not name string
                }
            }

            root.add(deviceNode);
        }

        // Custom renderer to display the action name instead of the supplier's toString()
        JTree tree = new JTree(root);
        tree.setCellRenderer(new DefaultTreeCellRenderer() {
            @Override
            public Component getTreeCellRendererComponent(JTree tree, Object value,
                                                          boolean sel, boolean expanded, boolean leaf, int row, boolean hasFocus) {
                if (value instanceof DefaultMutableTreeNode node
                        && node.getUserObject() instanceof Supplier<?> supplier) {
                    Object action = supplier.get();
                    if (action instanceof MeasurementAction ma) value = ma.getName();
                    else if (action instanceof SetAction sa) value = sa.getName();
                }
                return super.getTreeCellRendererComponent(tree, value, sel, expanded, leaf, row, hasFocus);
            }
        });

        return tree;
    }
}