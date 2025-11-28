package ui;

import dao.ExpenseDAO;
import dao.SettingsDAO;
import model.Expense;
import service.AnalyticsService;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.fx.ChartViewer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class AnalyticsController {

    @FXML
    private DatePicker monthPicker;

    @FXML
    private Label budgetWarningLabel;

    @FXML
    private Label highestSpendLabel;

    @FXML
    private StackPane categoryChartPane;

    @FXML
    private StackPane weeklyChartPane;

    @FXML
    private StackPane monthlyChartPane;

    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final SettingsDAO settingsDAO = new SettingsDAO();
    private final AnalyticsService analyticsService = new AnalyticsService();

    @FXML
    public void initialize() {
        monthPicker.setValue(LocalDate.now());
        monthPicker.valueProperty().addListener((obs, oldVal, newVal) -> loadAnalytics());
        loadAnalytics();
    }

    private void loadAnalytics() {
        LocalDate selectedDate = monthPicker.getValue();
        if (selectedDate == null) return;

        String yyyyMM = selectedDate.format(DateTimeFormatter.ofPattern("yyyyMM"));
        List<Expense> expenses = expenseDAO.getExpensesByMonth(yyyyMM);

        checkBudget(expenses);
        updateHighestSpendingDay(expenses);

        updateCategoryChart(expenses);
        updateWeeklyChart(expenses);
        updateMonthlyTrendChart(expenses);
    }

    private void updateHighestSpendingDay(List<Expense> expenses) {
        String day = analyticsService.highestSpendingDay(expenses);
        if (day != null) {
            highestSpendLabel.setText("Highest Spending Day: " + day);
        } else {
            highestSpendLabel.setText("");
        }
    }

    private void checkBudget(List<Expense> expenses) {
        if (!settingsDAO.hasBudget()) {
            budgetWarningLabel.setVisible(false);
            budgetWarningLabel.setManaged(false);
            return;
        }

        double budget = settingsDAO.getBudget();
        double total = analyticsService.calculateMonthlyTotal(expenses);

        if (analyticsService.exceedsBudget(total, budget)) {
            budgetWarningLabel.setText(String.format("Warning: Monthly total (%.2f) exceeds budget (%.2f)!", total, budget));
            budgetWarningLabel.setVisible(true);
            budgetWarningLabel.setManaged(true);
        } else {
            budgetWarningLabel.setVisible(false);
            budgetWarningLabel.setManaged(false);
        }
    }

    private void updateCategoryChart(List<Expense> expenses) {
        Map<String, Double> data = analyticsService.categoryTotals(expenses);
        DefaultPieDataset dataset = new DefaultPieDataset();
        data.forEach(dataset::setValue);

        JFreeChart chart = ChartFactory.createPieChart(
                "Expenses by Category",
                dataset,
                true,
                true,
                false
        );

        ChartViewer viewer = new ChartViewer(chart);
        categoryChartPane.getChildren().setAll(viewer);
    }

    private void updateWeeklyChart(List<Expense> expenses) {
        Map<Integer, Double> data = analyticsService.weeklyTotals(expenses);
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        // Sort by week number
        new TreeMap<>(data).forEach((week, amount) -> 
            dataset.addValue(amount, "Amount", "Week " + week)
        );

        JFreeChart chart = ChartFactory.createBarChart(
                "Weekly Totals",
                "Week",
                "Amount",
                dataset
        );

        ChartViewer viewer = new ChartViewer(chart);
        weeklyChartPane.getChildren().setAll(viewer);
    }

    private void updateMonthlyTrendChart(List<Expense> expenses) {
        // Compute daily totals locally since service doesn't expose it directly as a Map
        Map<String, Double> dailyTotals = expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getDate,
                        Collectors.summingDouble(Expense::getAmount)
                ));

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        // Sort by date
        new TreeMap<>(dailyTotals).forEach((date, amount) -> 
            dataset.addValue(amount, "Expenses", date.substring(8)) // Show only day part
        );

        JFreeChart chart = ChartFactory.createLineChart(
                "Daily Trend",
                "Day",
                "Amount",
                dataset
        );

        ChartViewer viewer = new ChartViewer(chart);
        monthlyChartPane.getChildren().setAll(viewer);
    }
}
