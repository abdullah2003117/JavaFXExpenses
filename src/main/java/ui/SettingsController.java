package ui;

import dao.SettingsDAO;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert.AlertType;

public class SettingsController {

    @FXML
    private TextField budgetField;

    @FXML
    private Button saveBudgetButton;

    private final SettingsDAO settingsDAO = new SettingsDAO();

    @FXML
    public void initialize() {
        loadBudget();
        saveBudgetButton.setOnAction(e -> saveBudget());
    }

    private void loadBudget() {
        if (settingsDAO.hasBudget()) {
            double budget = settingsDAO.getBudget();
            budgetField.setText(String.valueOf(budget));
        }
    }

    private void saveBudget() {
        String text = budgetField.getText();
        if (text == null || text.isEmpty()) {
            showAlert(AlertType.WARNING, "Validation Error", "Please enter a budget amount.");
            return;
        }

        try {
            double budget = Double.parseDouble(text);
            settingsDAO.setBudget(budget);
            showAlert(AlertType.INFORMATION, "Success", "Budget saved successfully!");
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Validation Error", "Invalid number format.");
        }
    }

    private void showAlert(AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
