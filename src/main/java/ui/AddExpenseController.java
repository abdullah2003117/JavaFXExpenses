package ui;

import dao.ExpenseDAO;
import model.Expense;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;

import java.time.LocalDate;

public class AddExpenseController {

    @FXML
    private TextField amountField;

    @FXML
    private ComboBox<String> categoryBox;

    @FXML
    private DatePicker datePicker;

    @FXML
    private TextArea noteBox;

    @FXML
    private Button saveButton;

    private final ExpenseDAO expenseDAO = new ExpenseDAO();

    @FXML
    public void initialize() {
        categoryBox.getItems().addAll("Food", "Transport", "Shopping", "Utility", "Health", "Entertainment", "Other");
        datePicker.setValue(LocalDate.now());
        
        saveButton.setOnAction(event -> saveExpense());
    }

    private void saveExpense() {
        String amountText = amountField.getText();
        String category = categoryBox.getValue();
        LocalDate date = datePicker.getValue();
        String note = noteBox.getText();

        if (amountText == null || amountText.isEmpty()) {
            showAlert("Validation Error", "Please enter an amount.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Amount must be a valid number.");
            return;
        }

        if (category == null || category.isEmpty()) {
            showAlert("Validation Error", "Please select a category.");
            return;
        }

        if (date == null) {
            showAlert("Validation Error", "Please select a date.");
            return;
        }

        Expense expense = new Expense(category, amount, date.toString(), note);
        expenseDAO.insertExpense(expense);

        showAlert("Success", "Expense added successfully!");
        clearFields();
    }

    private void clearFields() {
        amountField.clear();
        categoryBox.getSelectionModel().clearSelection();
        datePicker.setValue(LocalDate.now());
        noteBox.clear();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
