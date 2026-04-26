package net.jimthescientist.decscientific.gui;

import javax.swing.*;
import java.awt.*;

class GraphPanel extends JPanel {

    private double[] xData;
    private double[] yData;

    public void setData(double[] x, double[] y) {
        this.xData = x;
        this.yData = y;
        repaint(); // trigger redraw
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (xData == null || yData == null) return;

        Graphics2D g2 = (Graphics2D) g;

        int w = getWidth();
        int h = getHeight();

        // margins
        int padding = 40;

        // find bounds
        double xMin = xData[0], xMax = xData[0];
        double yMin = yData[0], yMax = yData[0];

        for (int i = 0; i < xData.length; i++) {
            xMin = Math.min(xMin, xData[i]);
            xMax = Math.max(xMax, xData[i]);
            yMin = Math.min(yMin, yData[i]);
            yMax = Math.max(yMax, yData[i]);
        }

        // scale factors
        double xScale = (w - 2.0 * padding) / (xMax - xMin);
        double yScale = (h - 2.0 * padding) / (yMax - yMin);
        g2.setColor(new Color(0, 0, 0));

        // draw axes
        g2.drawLine(padding, h - padding, w - padding, h - padding); // x-axis
        g2.drawLine(padding, padding, padding, h - padding);         // y-axis
        g2.setColor(new Color(255, 0, 0));

        // draw data
        for (int i = 0; i < xData.length - 1; i++) {

            int x1 = (int) (padding + (xData[i] - xMin) * xScale);
            int y1 = (int) (h - padding - (yData[i] - yMin) * yScale);

            int x2 = (int) (padding + (xData[i + 1] - xMin) * xScale);
            int y2 = (int) (h - padding - (yData[i + 1] - yMin) * yScale);

            g2.drawLine(x1, y1, x2, y2);
        }
    }
}