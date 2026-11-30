
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class GraphLab extends JFrame {

    private GraphPanel graphPanel;
    private JPanel equationList;

    private final List<JTextField> equationFields =
        new ArrayList<>();

    private JLabel resultLabel;
    private JTextField calculatorInput;

    private final Color[] colors = {
        new Color(45, 115, 255),
        new Color(230, 70, 90),
        new Color(20, 165, 120),
        new Color(160, 90, 220),
        new Color(235, 155, 35),
        new Color(30, 175, 190)
    };

    public GraphLab() {

        setTitle("GraphLab | Mathematical Workspace");
        setSize(1250, 800);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        graphPanel = new GraphPanel();

        JPanel sidebar = new JPanel(new BorderLayout());

        sidebar.setPreferredSize(new Dimension(340, 800));
        sidebar.setBackground(Color.WHITE);

        sidebar.setBorder(
            BorderFactory.createMatteBorder(
                0, 0, 0, 1,
                new Color(225, 228, 235)
            )
        );

        // Header
        JPanel header = new JPanel();

        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setBackground(Color.WHITE);

        header.setBorder(
            BorderFactory.createEmptyBorder(25, 20, 20, 20)
        );

        JLabel title = new JLabel("GraphLab");

        title.setFont(
            new Font("Arial", Font.BOLD, 29)
        );

        title.setForeground(new Color(35, 45, 65));

        JLabel subtitle = new JLabel(
            "Graphing & Scientific Calculator"
        );

        subtitle.setForeground(Color.GRAY);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        // Expressions
        JPanel equationSection = new JPanel(new BorderLayout());

        equationSection.setBackground(Color.WHITE);

        equationSection.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 15, 20)
        );

        JLabel expressionTitle = new JLabel("EXPRESSIONS");

        expressionTitle.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        equationSection.add(
            expressionTitle,
            BorderLayout.NORTH
        );

        equationList = new JPanel();

        equationList.setLayout(
            new BoxLayout(equationList, BoxLayout.Y_AXIS)
        );

        equationList.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(equationList);

        scrollPane.setBorder(null);

        scrollPane.getViewport().setBackground(Color.WHITE);

        equationSection.add(
            scrollPane,
            BorderLayout.CENTER
        );

        JPanel equationButtons = new JPanel(
            new GridLayout(1, 2, 8, 0)
        );

        equationButtons.setBackground(Color.WHITE);

        JButton addButton = new JButton("+ Add");
        JButton plotButton = new JButton("Plot All");

        styleButton(addButton);
        styleButton(plotButton);

        addButton.addActionListener(e -> addEquation(""));

        plotButton.addActionListener(e -> plotEquations());

        equationButtons.add(addButton);
        equationButtons.add(plotButton);

        equationSection.add(
            equationButtons,
            BorderLayout.SOUTH
        );

        // Scientific calculator
        JPanel calculatorSection = new JPanel();

        calculatorSection.setLayout(
            new BoxLayout(calculatorSection, BoxLayout.Y_AXIS)
        );

        calculatorSection.setBackground(
            new Color(248, 249, 252)
        );

        calculatorSection.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel calculatorTitle = new JLabel(
            "SCIENTIFIC CALCULATOR"
        );

        calculatorTitle.setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        calculatorInput = new JTextField();

        calculatorInput.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 40)
        );

        calculatorInput.setFont(
            new Font("Arial", Font.PLAIN, 16)
        );

        JButton calculateButton = new JButton("Calculate");

        styleButton(calculateButton);

        resultLabel = new JLabel("Result: ");

        resultLabel.setFont(
            new Font("Arial", Font.BOLD, 15)
        );

        calculateButton.addActionListener(e -> calculate());

        calculatorInput.addActionListener(e -> calculate());

        calculatorSection.add(calculatorTitle);
        calculatorSection.add(Box.createVerticalStrut(12));
        calculatorSection.add(calculatorInput);
        calculatorSection.add(Box.createVerticalStrut(10));
        calculatorSection.add(calculateButton);
        calculatorSection.add(Box.createVerticalStrut(12));
        calculatorSection.add(resultLabel);

        // Sidebar layout
        JPanel topSection = new JPanel(new BorderLayout());

        topSection.setBackground(Color.WHITE);
        topSection.add(header, BorderLayout.NORTH);
        topSection.add(equationSection, BorderLayout.CENTER);

        sidebar.add(topSection, BorderLayout.CENTER);
        sidebar.add(calculatorSection, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(graphPanel, BorderLayout.CENTER);

        // Initial equation
        addEquation("x^2");

        setVisible(true);
    }

    // Add equation input
    private void addEquation(String initialValue) {

        JTextField field = new JTextField(initialValue);

        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(190, 38));
        field.setMaximumSize(new Dimension(190, 38));

        int index = equationFields.size();

        equationFields.add(field);

        JPanel row = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 5, 8)
        );

        row.setBackground(Color.WHITE);

        row.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 55)
        );

        JLabel colorLabel = new JLabel("●");

        colorLabel.setFont(
            new Font("Arial", Font.BOLD, 18)
        );

        colorLabel.setForeground(
            colors[index % colors.length]
        );

        JButton removeButton = new JButton("×");

        removeButton.setForeground(Color.GRAY);
        removeButton.setBorderPainted(false);
        removeButton.setContentAreaFilled(false);

        removeButton.addActionListener(e -> {

            equationFields.remove(field);

            equationList.remove(row);

            equationList.revalidate();
            equationList.repaint();

            plotEquations();
        });

        row.add(colorLabel);
        row.add(field);
        row.add(removeButton);

        equationList.add(row);

        equationList.revalidate();
        equationList.repaint();
    }

    // Plot all equations
    private void plotEquations() {

        List<String> expressions = new ArrayList<>();

        try {

            for (JTextField field : equationFields) {

                String expression = field.getText().trim();

                if (expression.isEmpty()) {
                    continue;
                }

                if (expression.startsWith("y=")) {
                    expression = expression.substring(2);
                }

                new ExpressionParser(
                    expression,
                    0
                ).parse();

                expressions.add(expression);
            }

            graphPanel.setExpressions(expressions);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                this,
                "Please check your mathematical expression.",
                "Graphing Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Calculator
    private void calculate() {

        try {

            String expression =
                calculatorInput.getText().trim();

            double result = new ExpressionParser(
                expression,
                0
            ).parse();

            if (!Double.isFinite(result)) {
                throw new ArithmeticException();
            }

            resultLabel.setText("Result: " + result);

        } catch (Exception ex) {

            resultLabel.setText("Invalid expression");
        }
    }

    // Button styling
    private void styleButton(JButton button) {

        button.setFocusPainted(false);

        button.setBackground(new Color(45, 115, 255));

        button.setForeground(Color.WHITE);

        button.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        button.setBorder(
            BorderFactory.createEmptyBorder(
                10, 15, 10, 15
            )
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new GraphLab();
        });
    }
}
