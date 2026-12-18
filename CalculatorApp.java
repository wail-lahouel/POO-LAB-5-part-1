import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.DecimalFormat;

public class CalculatorApp extends JFrame {
    private final JTextField display = new JTextField("0");
    private final JTextArea history = new JTextArea();
    private final DecimalFormat format = new DecimalFormat("0.##########");

    private double firstNumber = 0;
    private String operator = "";
    private boolean startNewNumber = true;

    public CalculatorApp() {
        setTitle("Swing Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 430);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(12, 12));
        getContentPane().setBackground(new Color(25, 31, 45));

        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("SansSerif", Font.BOLD, 30));
        display.setBackground(new Color(238, 243, 250));
        display.setForeground(new Color(25, 31, 45));
        display.setBorder(new EmptyBorder(14, 12, 14, 12));

        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
        leftPanel.setBackground(new Color(25, 31, 45));
        leftPanel.setBorder(new EmptyBorder(12, 12, 12, 0));
        leftPanel.add(display, BorderLayout.NORTH);
        leftPanel.add(createKeypad(), BorderLayout.CENTER);

        history.setEditable(false);
        history.setFont(new Font("Monospaced", Font.PLAIN, 13));
        history.setBackground(new Color(238, 243, 250));
        history.setForeground(new Color(40, 50, 65));
        history.setLineWrap(true);
        JScrollPane historyScroll = new JScrollPane(history);
        historyScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 120, 150)), "History"));
        historyScroll.setPreferredSize(new Dimension(165, 0));

        add(leftPanel, BorderLayout.CENTER);
        add(historyScroll, BorderLayout.EAST);
    }

    private JPanel createKeypad() {
        JPanel panel = new JPanel(new GridLayout(5, 4, 8, 8));
        panel.setBackground(new Color(25, 31, 45));
        String[] keys = {
                "7", "8", "9", "/",
                "4", "5", "6", "*",
                "1", "2", "3", "-",
                "0", ".", "=", "+",
                "C", "+/-", "⌫", "CE"
        };

        for (String key : keys) {
            JButton button = new JButton(key);
            button.setFont(new Font("SansSerif", Font.BOLD, 19));
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
            button.setForeground(Color.WHITE);
            button.setBackground(isOperator(key) ? new Color(49, 119, 190)
                    : (key.equals("C") || key.equals("CE") ? new Color(190, 75, 75)
                    : new Color(55, 65, 85)));
            button.addActionListener(this::handleButton);
            panel.add(button);
        }
        return panel;
    }

    private boolean isOperator(String key) {
        return key.equals("+") || key.equals("-") || key.equals("*")
                || key.equals("/") || key.equals("=");
    }

    private void handleButton(ActionEvent event) {
        String key = ((JButton) event.getSource()).getText();
        // Small press feedback without requiring custom painting.
        JButton source = (JButton) event.getSource();
        Color oldColor = source.getBackground();
        source.setBackground(new Color(115, 155, 205));
        Timer feedback = new Timer(110, e -> source.setBackground(oldColor));
        feedback.setRepeats(false);
        feedback.start();

        if (key.matches("[0-9]")) {
            enterDigit(key);
        } else if (key.equals(".")) {
            enterDecimalPoint();
        } else if (key.equals("C")) {
            clearAll();
        } else if (key.equals("CE")) {
            display.setText("0");
            startNewNumber = true;
        } else if (key.equals("⌫")) {
            deleteLastDigit();
        } else if (key.equals("+/-")) {
            changeSign();
        } else if (key.equals("=")) {
            calculateResult();
        } else {
            chooseOperator(key);
        }
    }

    private void enterDigit(String digit) {
        if (startNewNumber || display.getText().equals("0")) {
            display.setText(digit);
            startNewNumber = false;
        } else {
            display.setText(display.getText() + digit);
        }
    }

    private void enterDecimalPoint() {
        if (startNewNumber) {
            display.setText("0.");
            startNewNumber = false;
        } else if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private void chooseOperator(String selectedOperator) {
        try {
            firstNumber = Double.parseDouble(display.getText());
            operator = selectedOperator;
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            showError("Invalid number");
        }
    }

    private void calculateResult() {
        if (operator.isEmpty()) return;
        try {
            double secondNumber = Double.parseDouble(display.getText());
            double result;
            switch (operator) {
                case "+" -> result = firstNumber + secondNumber;
                case "-" -> result = firstNumber - secondNumber;
                case "*" -> result = firstNumber * secondNumber;
                case "/" -> {
                    if (secondNumber == 0) {
                        showError("Division by zero is not allowed.");
                        return;
                    }
                    result = firstNumber / secondNumber;
                }
                default -> { return; }
            }
            String expression = format.format(firstNumber) + " " + operator + " "
                    + format.format(secondNumber) + " = " + format.format(result);
            history.append(expression + "\n");
            display.setText(format.format(result));
            operator = "";
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            showError("Invalid number");
        }
    }

    private void changeSign() {
        try {
            double value = Double.parseDouble(display.getText());
            display.setText(format.format(-value));
        } catch (NumberFormatException ex) {
            showError("Invalid number");
        }
    }

    private void deleteLastDigit() {
        String value = display.getText();
        if (startNewNumber || value.length() <= 1
                || (value.length() == 2 && value.startsWith("-"))) {
            display.setText("0");
            startNewNumber = true;
        } else {
            display.setText(value.substring(0, value.length() - 1));
        }
    }

    private void clearAll() {
        display.setText("0");
        firstNumber = 0;
        operator = "";
        startNewNumber = true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Calculator error", JOptionPane.ERROR_MESSAGE);
        clearAll();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CalculatorApp().setVisible(true));
    }
}
