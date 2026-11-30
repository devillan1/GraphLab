
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class GraphPanel extends JPanel {

    private final List<String> expressions = new ArrayList<>();

    private final Color[] colors = {
        new Color(45, 115, 255),
        new Color(230, 70, 90),
        new Color(20, 165, 120),
        new Color(160, 90, 220),
        new Color(235, 155, 35),
        new Color(30, 175, 190)
    };

    private double scale = 50;
    private double offsetX = 0;
    private double offsetY = 0;

    private int lastMouseX;
    private int lastMouseY;

    public GraphPanel() {

        setBackground(Color.WHITE);

        // Drag graph
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastMouseX = e.getX();
                lastMouseY = e.getY();
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {

                offsetX += e.getX() - lastMouseX;
                offsetY += e.getY() - lastMouseY;

                lastMouseX = e.getX();
                lastMouseY = e.getY();

                repaint();
            }
        });

        // Zoom graph
        addMouseWheelListener(e -> {

            double oldScale = scale;

            if (e.getWheelRotation() < 0) {
                scale *= 1.12;
            } else {
                scale /= 1.12;
            }

            scale = Math.max(8, Math.min(200, scale));

            double mouseX = e.getX() - getWidth() / 2.0 - offsetX;
            double mouseY = e.getY() - getHeight() / 2.0 - offsetY;

            offsetX += mouseX * (1 - scale / oldScale);
            offsetY += mouseY * (1 - scale / oldScale);

            repaint();
        });
    }

    public void setExpressions(List<String> newExpressions) {

        expressions.clear();
        expressions.addAll(newExpressions);

        repaint();
    }

    private int centerX() {
        return (int)(getWidth() / 2.0 + offsetX);
    }

    private int centerY() {
        return (int)(getHeight() / 2.0 + offsetY);
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        int width = getWidth();
        int height = getHeight();

        int cx = centerX();
        int cy = centerY();

        drawGrid(g2, width, height, cx, cy);
        drawAxes(g2, width, height, cx, cy);

        for (int i = 0; i < expressions.size(); i++) {

            drawFunction(
                g2,
                expressions.get(i),
                colors[i % colors.length],
                width,
                height,
                cx,
                cy
            );
        }
    }

    // Coordinate grid
    private void drawGrid(
        Graphics2D g2,
        int width,
        int height,
        int cx,
        int cy
    ) {

        g2.setColor(new Color(235, 237, 242));

        int step = (int)scale;

        int startX = Math.floorMod(cx, step);
        int startY = Math.floorMod(cy, step);

        for (int x = startX; x < width; x += step) {
            g2.drawLine(x, 0, x, height);
        }

        for (int y = startY; y < height; y += step) {
            g2.drawLine(0, y, width, y);
        }
    }

    // Coordinate axes and labels
    private void drawAxes(
        Graphics2D g2,
        int width,
        int height,
        int cx,
        int cy
    ) {

        g2.setColor(new Color(65, 70, 80));
        g2.setStroke(new BasicStroke(1.8f));

        g2.drawLine(0, cy, width, cy);
        g2.drawLine(cx, 0, cx, height);

        g2.setFont(new Font("Arial", Font.PLAIN, 11));

        int step = (int)scale;

        for (int px = Math.floorMod(cx, step);
             px < width; px += step) {

            int value = (int)Math.round((px - cx) / scale);

            if (Math.abs(px - cx) > 15) {
                g2.drawString(
                    String.valueOf(value),
                    px + 3,
                    cy + 15
                );
            }
        }

        for (int py = Math.floorMod(cy, step);
             py < height; py += step) {

            int value = (int)Math.round((cy - py) / scale);

            if (Math.abs(py - cy) > 15) {
                g2.drawString(
                    String.valueOf(value),
                    cx + 5,
                    py - 3
                );
            }
        }

        g2.drawString("0", cx + 5, cy + 15);
    }

    // Function plotting
    private void drawFunction(
        Graphics2D g2,
        String expression,
        Color color,
        int width,
        int height,
        int cx,
        int cy
    ) {

        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.5f));

        int previousX = 0;
        int previousY = 0;

        boolean previousValid = false;

        for (int px = 0; px < width; px++) {

            double x = (px - cx) / scale;

            try {

                double y = new ExpressionParser(
                    expression,
                    x
                ).parse();

                if (!Double.isFinite(y) ||
                    Math.abs(y) > height * 10.0 / scale) {

                    previousValid = false;
                    continue;
                }

                int py = cy - (int)(y * scale);

                // Avoid drawing lines across discontinuities
                if (previousValid &&
                    Math.abs(py - previousY) < height * 0.08) {

                    g2.drawLine(
                        previousX,
                        previousY,
                        px,
                        py
                    );
                }

                previousX = px;
                previousY = py;

                previousValid = true;

            } catch (Exception ex) {

                previousValid = false;
            }
        }
    }
}
