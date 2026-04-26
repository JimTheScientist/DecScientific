package net.jimthescientist.decscientific.gui;

import net.jimthescientist.decscientific.DecScientific;
import net.jimthescientist.decscientific.device.TestDevice;
import net.jimthescientist.decscientific.device.TestDevice.MeasurementAction;
import net.jimthescientist.decscientific.device.TestDevice.SetAction;

import javax.swing.*;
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

        independentButton.setBounds(0, 200, 200, 200);
        dependentButton.setBounds(200, 200, 200, 200);
        frame.add(independentButton);
        frame.add(dependentButton);
        frame.setSize(500, 600);
        frame.setLayout(null);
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