package service;

import model.Expense;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsService {

    public double calculateMonthlyTotal(List<Expense> expenses) {
        return expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();
    }

    public Map<String, Double> categoryTotals(List<Expense> expenses) {
        return expenses.stream()
                .collect(Collectors.groupingBy(
                        Expense::getCategory,
                        Collectors.summingDouble(Expense::getAmount)
                ));
    }

    public Map<Integer, Double> weeklyTotals(List<Expense> expenses) {
        Map<Integer, Double> totals = new HashMap<>();
        // Assuming date format is yyyy-MM-dd as used in DAO
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        for (Expense e : expenses) {
            if (e.getDate() == null || e.getDate().isEmpty()) {
                continue;
            }
            try {
                LocalDate date = LocalDate.parse(e.getDate(), formatter);
                int weekNumber = date.get(weekFields.weekOfWeekBasedYear());
                totals.merge(weekNumber, e.getAmount(), Double::sum);
            } catch (Exception ex) {
                System.err.println("Error parsing date for expense ID " + e.getId() + ": " + ex.getMessage());
            }
        }
        return totals;
    }

    public String highestSpendingDay(List<Expense> expenses) {
        if (expenses == null || expenses.isEmpty()) {
            return null;
        }

        Map<String, Double> dailyTotals = expenses.stream()
                .filter(e -> e.getDate() != null)
                .collect(Collectors.groupingBy(
                        Expense::getDate,
                        Collectors.summingDouble(Expense::getAmount)
                ));

        return dailyTotals.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    public boolean exceedsBudget(double total, double budget) {
        return total > budget;
    }
}
