package org.example;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TransactionHelper {

    public static void sortByDateDescending(List<Transaction> transactions) {
        transactions.sort(Comparator.comparing(Transaction::getDate).reversed());
    }

    public static void sortByAmountDescending(List<Transaction> transactions) {
        transactions.sort(Comparator.comparing(Transaction::getAmount).reversed());
    }

    public static List<Transaction> getRecentTransactions(List<Transaction> transactions, int days) {
        long timeLimit = System.currentTimeMillis() - (days * 24L * 60 * 60 * 1000);
        return transactions.stream()
                .filter(t -> t.getDate().getTime() >= timeLimit)
                .collect(Collectors.toList());
    }

    public static Map<String, List<Transaction>> groupByType(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getType));
    }

    public static double getTotalByType(List<Transaction> transactions, String type) {
        return transactions.stream()
                .filter(t -> t.getType().equals(type))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public static void printTransactionsTable(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("Нет транзакций для отображения.");
            return;
        }

        System.out.println("\n" + "=".repeat(90));
        System.out.println(Transaction.getTableHeader());
        System.out.println("=".repeat(90));

        for (Transaction transaction : transactions) {
            System.out.println(transaction.toTableRow());
        }

        System.out.println("=".repeat(90));

        double totalDeposits = getTotalByType(transactions, "DEPOSIT");
        double totalWithdrawals = getTotalByType(transactions, "WITHDRAWAL");
        System.out.printf("Итого пополнений: +%.2f руб. | Итого снятий: -%.2f руб. | Баланс: %.2f руб.\n",
                totalDeposits, totalWithdrawals, (totalDeposits - totalWithdrawals));
    }

    public static void printTransactionStats(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            System.out.println("Нет транзакций для анализа.");
            return;
        }

        double totalDeposits = getTotalByType(transactions, "DEPOSIT");
        double totalWithdrawals = getTotalByType(transactions, "WITHDRAWAL");
        long depositCount = transactions.stream().filter(Transaction::isDeposit).count();
        long withdrawalCount = transactions.stream().filter(Transaction::isWithdrawal).count();

        System.out.println("\n Статистика ТРАНЗАКЦИЙ ");
        System.out.printf("Всего транзакций: %d\n", transactions.size());
        System.out.printf("Пополнений: %d на сумму %.2f руб.\n", depositCount, totalDeposits);
        System.out.printf("Снятий: %d на сумму %.2f руб.\n", withdrawalCount, totalWithdrawals);
        System.out.printf("Чистый прирост: %.2f руб.\n", (totalDeposits - totalWithdrawals));

        if (!transactions.isEmpty()) {
            Transaction oldest = transactions.stream().min(Comparator.comparing(Transaction::getDate)).get();
            Transaction newest = transactions.stream().max(Comparator.comparing(Transaction::getDate)).get();
            System.out.printf("Период: с %s по %s\n", oldest.getFormattedDate(), newest.getFormattedDate());
        }

    }
}