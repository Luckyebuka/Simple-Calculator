package com.mycompany.finalprojectcalculator;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleGroup;
import java.util.Stack;
import javafx.fxml.Initializable;
import javafx.scene.control.ToggleButton;

public class PrimaryController implements Initializable {

    @FXML
    private TextField tf;

    @FXML
    private ToggleGroup modeGroup;
    @FXML
    private ToggleButton BIN, DEC, HEX, OCT;
    
    @FXML
    private Button btnA, btnB, btnC, btnD, btnE, btnF;

    private String input = "";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        modeGroup = new ToggleGroup();
        BIN.setToggleGroup(modeGroup);
        DEC.setToggleGroup(modeGroup);
        HEX.setToggleGroup(modeGroup);
        OCT.setToggleGroup(modeGroup);
    }

    enum Mode {
        BIN, DEC, HEX, OCT
    }

    private Mode currentMode = Mode.DEC;

    @FXML
    private void handleButtonAction(ActionEvent event) {
        Button btn = (Button) event.getSource();
        String value = btn.getText();

        switch (value) {
            case "Clear":
                input = "";
                break;
            case "=":
                input = calculate(input);
                break;
            case "+/-":
                input = toggleSign(input);
                break;
            case "%":
                input = percent(input);
                break;
            default:
                input += value;
                break;
        }

        tf.setText(input);
    }

    @FXML
    private void handleModeSwitch(ActionEvent event) {
        ToggleButton selected = (ToggleButton) modeGroup.getSelectedToggle();
        if (selected != null) {
            String currentText = tf.getText();

            try {
                int value = parseInputAsDecimal(currentText); // Always parse current value as decimal

                switch (selected.getText()) {
                    case "Bin":
                        currentMode = Mode.BIN;
                        tf.setText(Integer.toBinaryString(value));
                        showHexButtons(false);
                        break;
                    case "Dec":
                        currentMode = Mode.DEC;
                        tf.setText(String.valueOf(value));
                        showHexButtons(false);
                        break;
                    case "Hex":
                        currentMode = Mode.HEX;
                        tf.setText(Integer.toHexString(value).toUpperCase());
                        showHexButtons(true);
                        break;
                    case "Oct":
                        currentMode = Mode.OCT;
                        tf.setText(Integer.toOctalString(value));
                        showHexButtons(false);
                        break;
                }
                input = tf.getText();
            } catch (Exception e) {
                tf.setText("Error");
                input = "";
            }
        }
    }


    private String calculate(String expr) {
        try {
            if (!isValidInput(expr)) {
                return "Error";
            }

            Stack<Double> numbers = new Stack<>();
            Stack<Character> operators = new Stack<>();
            for (int i = 0; i < expr.length(); ) {
                char c = expr.charAt(i);
                if (Character.isDigit(c) || (c >= 'A' && c <= 'F') || c == '.' || (c == '-' && (i == 0 || "+-*/^".indexOf(expr.charAt(i - 1)) != -1))) {
                    int j = i;
                    if (expr.charAt(i) == '-') j++;
                    while (j < expr.length() && (Character.isDigit(expr.charAt(j)) || (expr.charAt(j) >= 'A' && expr.charAt(j) <= 'F') || expr.charAt(j) == '.')) {
                        j++;
                    }
                    double num = parseNumber(expr.substring(i, j));
                    numbers.push(num);
                    i = j;
                } else if ("+-*/^".indexOf(c) != -1) {
                    while (!operators.isEmpty() && hasPrecedence(c, operators.peek())) {
                        compute(numbers, operators);
                    }
                    operators.push(c);
                    i++;
                } else {
                    return "Error";
                }
            }
            while (!operators.isEmpty()) {
                compute(numbers, operators);
            }
            return formatOutput(numbers.pop());
        } catch (Exception e) {
            return "Error";
        }
    }

    private boolean hasPrecedence(char current, char previous) {
        if (previous == '(' || previous == ')') return false;
        if (current == '^') return false;
        return !((current == '*' || current == '/') && (previous == '+' || previous == '-'));
    }

    private void compute(Stack<Double> numbers, Stack<Character> operators) {
        double b = numbers.pop();
        double a = numbers.pop();
        char op = operators.pop();

        switch (op) {
            case '+': numbers.push(a + b); break;
            case '-': numbers.push(a - b); break;
            case '*': numbers.push(a * b); break;
            case '/':
                if (b == 0) throw new ArithmeticException("Divide by zero");
                numbers.push(a / b);
                break;
            case '^': numbers.push(Math.pow(a, b)); break;
        }
    }

    private String toggleSign(String value) {
        try {
            double num = parseNumber(value);
            return formatOutput(-num);
        } catch (NumberFormatException e) {
            return "Error";
        }
    }

    private String percent(String value) {
        try {
            double num = parseNumber(value);
            return formatOutput(num / 100);
        } catch (NumberFormatException e) {
            return "Error";
        }
    }
    
    private int parseInputAsDecimal(String text) {
        if (text == null || text.isEmpty()) return 0;

        switch (currentMode) {
            case BIN: return Integer.parseInt(text, 2);
            case OCT: return Integer.parseInt(text, 8);
            case HEX: return Integer.parseInt(text, 16);
            case DEC:
            default: return Integer.parseInt(text);
        }
    }


    private double parseNumber(String num) {
        switch (currentMode) {
            case BIN: return Integer.parseInt(num, 2);
            case OCT: return Integer.parseInt(num, 8);
            case HEX: return Integer.parseInt(num, 16);
            case DEC:
            default: return Double.parseDouble(num);
        }
    }

    private String formatOutput(double result) {
        switch (currentMode) {
            case BIN:
                return Integer.toBinaryString((int) result);
            case OCT:
                return Integer.toOctalString((int) result);
            case HEX:
                return Integer.toHexString((int) result).toUpperCase();
            case DEC:
            default:
                // Check if result is whole number or not
                if (result == (int) result) {
                    return String.valueOf((int) result);  // no decimal point for 5.0 ➔ 5
                } else {
                    return String.valueOf(result);  // show decimal normally
                }
        }
    }
    private void showHexButtons(boolean visible) {
        btnA.setVisible(visible);
        btnB.setVisible(visible);
        btnC.setVisible(visible);
        btnD.setVisible(visible);
        btnE.setVisible(visible);
        btnF.setVisible(visible);
}


    private boolean isValidInput(String expr) {
        switch (currentMode) {
            case BIN: return expr.matches("[01+\\-*/^]+");
            case OCT: return expr.matches("[0-7+\\-*/^]+");
            case HEX: return expr.matches("[0-9A-F+\\-*/^]+");
            case DEC: return expr.matches("[0-9+\\-*/.^]+");
            default: return false;
        }
    }
}
