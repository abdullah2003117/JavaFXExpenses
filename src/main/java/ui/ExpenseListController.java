package ui;

import dao.ExpenseDAO;
import model.Expense;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

public class ExpenseListController {

    @FXML
    private TableView<Expense> expenseTable;

    @FXML
    private TableColumn<Expense, String> categoryColumn;

    @FXML
    private TableColumn<Expense, Double> amountColumn;

    @FXML
    private TableColumn<Expense, String> dateColumn;

    @FXML
    private TableColumn<Expense, String> noteColumn;

    @FXML
    private Button refreshButton;

    @FXML
    private Button deleteButton;

    private final ExpenseDAO expenseDAO = new ExpenseDAO();

    @FXML
    public void initialize() {
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        noteColumn.setCellValueFactory(new PropertyValueFactory<>("note"));

        refreshButton.setOnAction(e -> loadExpenses());
        deleteButton.setOnAction(e -> deleteSelectedExpense());

        loadExpenses();
    }

    private void loadExpenses() {
        ObservableList<Expense> expenses = FXCollections.observableArrayList(expenseDAO.getAllExpenses());
        expenseTable.setItems(expenses);
    }

    private void deleteSelectedExpense() {
        Expense selected = expenseTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Selection");
            alert.setHeaderText(null);
            alert.setContentText("Please select an expense to delete.");
            alert.showAndWait();
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to delete this expense?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            expenseDAO.deleteExpense(selected.getId());
            loadExpenses();
        }
    }
}
