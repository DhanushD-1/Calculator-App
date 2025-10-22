import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Calculator extends JFrame implements ActionListener {
    private JTextField expressionField;   // Shows full expression like "1+2"
    private JTextField inputField;        // Shows current number being typed
    private StringBuilder currentInput;
    private StringBuilder expression;
    private String operator = "";
    private double num1 = 0, num2 = 0;
    private boolean startNewInput = true;

    public Calculator() {
        setTitle("Calculator");
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        expressionField = new JTextField();
        expressionField.setEditable(false);
        expressionField.setFont(new Font("Arial", Font.PLAIN, 18));
        expressionField.setHorizontalAlignment(JTextField.RIGHT);

        inputField = new JTextField();
        inputField.setEditable(false);
        inputField.setFont(new Font("Arial", Font.BOLD, 28));
        inputField.setHorizontalAlignment(JTextField.RIGHT);

        currentInput = new StringBuilder();
        expression = new StringBuilder();

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 8, 8));

        String[] buttons = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", ".", "=", "+",
            "C", "<-"
        };

        for (String text : buttons) {
            JButton btn = new JButton(text);
            btn.setFont(new Font("Arial", Font.BOLD, 22));
            btn.addActionListener(this);
            buttonPanel.add(btn);
        }

        // Add expression and input fields at top
        setLayout(new BorderLayout(8, 8));
        JPanel displayPanel = new JPanel(new GridLayout(2, 1));
        displayPanel.add(expressionField);
        displayPanel.add(inputField);

        add(displayPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
    }

    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if (cmd.matches("[0-9]") || cmd.equals(".")) {
            if (startNewInput) {
                currentInput.setLength(0);
                startNewInput = false;
            }
            if (!(cmd.equals(".") && currentInput.toString().contains("."))) {
                currentInput.append(cmd);
                inputField.setText(currentInput.toString());
            }
        } else if (cmd.matches("[+\\-*/]")) {
            if (currentInput.length() != 0) {
                if (operator.isEmpty()) {
                    num1 = Double.parseDouble(currentInput.toString());
                } else {
                    num2 = Double.parseDouble(currentInput.toString());
                    num1 = calculate(num1, num2, operator);
                    inputField.setText(removeTrailingZero(num1));
                }
                operator = cmd;
                expression.setLength(0);
                expression.append(removeTrailingZero(num1)).append(" ").append(operator).append(" ");
                expressionField.setText(expression.toString());
                startNewInput = true;
            } else if (!operator.isEmpty()) {
                operator = cmd; // allows operator change if no new input
                expression.setLength(expression.length() - 2);
                expression.append(operator).append(" ");
                expressionField.setText(expression.toString());
            }
        } else if (cmd.equals("=")) {
            if (!operator.isEmpty() && currentInput.length() != 0) {
                num2 = Double.parseDouble(currentInput.toString());
                double result = calculate(num1, num2, operator);
                inputField.setText(removeTrailingZero(result));
                expression.append(removeTrailingZero(num2)).append(" =");
                expressionField.setText(expression.toString());
                operator = "";
                num1 = result;
                startNewInput = true;
            }
        } else if (cmd.equals("C")) {
            currentInput.setLength(0);
            expression.setLength(0);
            inputField.setText("");
            expressionField.setText("");
            operator = "";
            num1 = num2 = 0;
            startNewInput = true;
        } else if (cmd.equals("<-")) {
            if (currentInput.length() > 0 && !startNewInput) {
                currentInput.setLength(currentInput.length() - 1);
                inputField.setText(currentInput.toString());
            }
        }
    }

    private double calculate(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b != 0 ? a / b : Double.NaN;
        }
        return 0;
    }

    private String removeTrailingZero(double val) {
        if ((val == Math.floor(val)) && !Double.isInfinite(val)) {
            return String.valueOf((long) val);
        } else {
            return String.valueOf(val);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Calculator calc = new Calculator();
            calc.setVisible(true);
        });
    }
}
