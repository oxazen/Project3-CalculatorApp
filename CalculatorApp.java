import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class CalculatorApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Kalkulator");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            
            CalculatorPanel calculatorPanel = new CalculatorPanel();
            frame.add(calculatorPanel);
            
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

class CalculatorPanel extends JPanel {
    private JTextField display;
    private JPanel buttonPanel;
    private CalculatorLogic calculator;
    private String currentInput;
    private boolean newInput;
    private String operator;
    private double result;
    
    private final Color DARK_GRAY = new Color(51, 51, 51);
    private final Color ORANGE = new Color(255, 149, 0);
    private final Color LIGHT_GRAY = new Color(165, 165, 165);
    
    public CalculatorPanel() {
        calculator = new CalculatorLogic();
        currentInput = "0";
        newInput = true;
        operator = "";
        result = 0;
        
        setLayout(new BorderLayout());
        setBackground(Color.BLACK);
        
        createDisplay();
        createButtons();
    }
    
    private void createDisplay() {
        display = new JTextField("0");
        display.setEditable(false);
        display.setBackground(Color.BLACK);
        display.setForeground(Color.WHITE);
        display.setFont(new Font("Arial", Font.BOLD, 48));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(display, BorderLayout.NORTH);
    }
    
    private void createButtons() {
        buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 10, 10));
        buttonPanel.setBackground(Color.BLACK);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        String[] buttons = {
            "C", "±", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", "", ".", "="
        };
        
        for (String text : buttons) {
            JButton button = createButton(text);
            buttonPanel.add(button);
        }
        add(buttonPanel, BorderLayout.CENTER);
    }
    
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 24));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        
        if (text.isEmpty()) {
            button.setEnabled(false);
            button.setBackground(Color.BLACK);
        } else if (text.equals("C") || text.equals("±") || text.equals("%")) {
            button.setBackground(LIGHT_GRAY);
            button.setForeground(Color.BLACK);
        } else if (text.equals("÷") || text.equals("×") || text.equals("-") || 
                   text.equals("+") || text.equals("=")) {
            button.setBackground(ORANGE);
            button.setForeground(Color.WHITE);
        } else {
            button.setBackground(DARK_GRAY);
            button.setForeground(Color.WHITE);
        }
        
        button.addActionListener(new ButtonClickListener());
        return button;
    }
    
    private class ButtonClickListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();
            
            switch (command) {
                case "0": case "1": case "2": case "3": case "4":
                case "5": case "6": case "7": case "8": case "9":
                    inputNumber(command); break;
                case ".": inputDecimal(); break;
                case "+": case "-": case "×": case "÷": setOperator(command); break;
                case "=": calculate(); break;
                case "C": clear(); break;
                case "±": toggleSign(); break;
                case "%": percentage(); break;
            }
        }
    }
    
    private void inputNumber(String number) {
        if (newInput) {
            currentInput = number;
            newInput = false;
        } else {
            currentInput = currentInput.equals("0") ? number : currentInput + number;
        }
        updateDisplay();
    }
    
    private void inputDecimal() {
        if (newInput) {
            currentInput = "0.";
            newInput = false;
        } else if (!currentInput.contains(".")) {
            currentInput += ".";
        }
        updateDisplay();
    }
    
    private void setOperator(String op) {
        if (!operator.isEmpty() && !newInput) calculate();
        operator = op;
        result = Double.parseDouble(currentInput);
        newInput = true;
    }
    
    private void calculate() {
        if (operator.isEmpty()) return;
        
        double secondOperand = Double.parseDouble(currentInput);
        switch (operator) {
            case "+": result = calculator.add(result, secondOperand); break;
            case "-": result = calculator.subtract(result, secondOperand); break;
            case "×": result = calculator.multiply(result, secondOperand); break;
            case "÷": 
                if (secondOperand != 0) result = calculator.divide(result, secondOperand);
                else { display.setText("Error"); return; }
                break;
        }
        
        currentInput = (result == (long) result) ? String.valueOf((long) result) : String.valueOf(result);
        operator = "";
        newInput = true;
        updateDisplay();
    }
    
    private void clear() {
        currentInput = "0";
        operator = "";
        result = 0;
        newInput = true;
        updateDisplay();
    }
    
    private void toggleSign() {
        double value = Double.parseDouble(currentInput);
        value = -value;
        currentInput = (value == (long) value) ? String.valueOf((long) value) : String.valueOf(value);
        updateDisplay();
    }
    
    private void percentage() {
        double value = Double.parseDouble(currentInput);
        value = value / 100;
        currentInput = (value == (long) value) ? String.valueOf((long) value) : String.valueOf(value);
        updateDisplay();
    }
    
    private void updateDisplay() {
        String displayText = currentInput;
        if (displayText.length() > 12) {
            try {
                double value = Double.parseDouble(currentInput);
                displayText = String.format("%.6e", value);
            } catch (NumberFormatException e) {
                displayText = "Error";
            }
        }
        display.setText(displayText);
    }
    
    public Dimension getPreferredSize() {
        return new Dimension(350, 500);
    }
}

class CalculatorLogic {
    public double add(double a, double b) { return a + b; }
    public double subtract(double a, double b) { return a - b; }
    public double multiply(double a, double b) { return a * b; }
    public double divide(double a, double b) { 
        if (b == 0) throw new ArithmeticException("Division by zero");
        return a / b; 
    }
}