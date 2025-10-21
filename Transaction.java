package org.example;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

public class Transaction {
    private String id;
    private String type; // "DEPOSIT" или "WITHDRAWAL"
    private double amount;
    private Date date;
    private String description;
    private String accountNumber;
    private static final SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss");

    public Transaction(String type, double amount, String description) {
        validateType(type);
        validateAmount(amount);

        this.id = UUID.randomUUID().toString();
        this.type = type.toUpperCase();
        this.amount = amount;
        this.date = new Date();
        this.description = description != null ? description.trim() : "";
        this.accountNumber = "";

        if (this.description.isEmpty()) {
            this.description = generateDefaultDescription();
        }
    }

    public Transaction(String type, double amount, String description, String accountNumber) {
        this(type, amount, description);
        this.accountNumber = accountNumber != null ? accountNumber : "";
    }

    private void validateType(String type) {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Тип транзакции не может быть пустым");
        }

        String normalizedType = type.toUpperCase();
        if (!normalizedType.equals("DEPOSIT") && !normalizedType.equals("WITHDRAWAL")) {
            throw new IllegalArgumentException("Тип транзакции должен быть DEPOSIT или WITHDRAWAL");
        }
    }

    private void validateAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма транзакции должна быть положительной");
        }
        if (amount > 1_000_000_000) {
            throw new IllegalArgumentException("Сумма транзакции слишком большая");
        }
    }

    private String generateDefaultDescription() {
        if ("DEPOSIT".equals(type)) {
            return "Пополнение счета";
        } else {
            return "Снятие наличных";
        }
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public Date getDate() { return new Date(date.getTime()); }
    public String getDescription() { return description; }
    public String getAccountNumber() { return accountNumber; }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber != null ? accountNumber : "";
    }

    public String getFormattedDate() {
        return sdf.format(date);
    }

    public String getAmountWithSign() {
        return ("DEPOSIT".equals(type) ? "+" : "-") + String.format("%.2f", amount);
    }

    public String getAmountWithCurrency() {
        return String.format("%.2f руб.", amount);
    }

    public boolean isDeposit() {
        return "DEPOSIT".equals(type);
    }

    public boolean isWithdrawal() {
        return "WITHDRAWAL".equals(type);
    }

    public String getTypeInRussian() {
        return isDeposit() ? "Пополнение" : "Снятие";
    }

    @Override
    public String toString() {
        String sign = isDeposit() ? "+" : "-";
        String accountInfo = accountNumber.isEmpty() ? "" : " | Счет: " + accountNumber;
        return String.format("[%s] %s%s руб. - %s (%s)%s",
                getFormattedDate(), sign, String.format("%.2f", amount),
                description, id.substring(0, 8), accountInfo);
    }

    public String toShortString() {
        return String.format("%s %s - %s",
                getFormattedDate(), getAmountWithSign(), description);
    }

    public String toDetailedString() {
        return String.format(
                " Детали ТРАНЗАКЦИИ \n" +
                        "ID: %s\n" +
                        "Счет: %s\n" +
                        "Тип: %s\n" +
                        "Сумма: %s\n" +
                        "Дата: %s\n" +
                        "Описание: %s\n",
                id.substring(0, 8),
                accountNumber.isEmpty() ? "Не указан" : accountNumber,
                getTypeInRussian(),
                getAmountWithSign() + " руб.",
                getFormattedDate(),
                description
        );
    }

    public String toTableRow() {
        return String.format("| %-19s | %-10s | %-12s | %-30s | %-8s |",
                getFormattedDate(),
                getTypeInRussian(),
                getAmountWithSign() + " руб.",
                description.length() > 30 ? description.substring(0, 27) + "..." : description,
                id.substring(0, 8)
        );
    }

    public static String getTableHeader() {
        return String.format("| %-19s | %-10s | %-12s | %-30s | %-8s |",
                "Дата и время", "Тип", "Сумма", "Описание", "ID"
        );
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Transaction that = (Transaction) obj;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public boolean isOldTransaction() {
        long thirtyDaysInMillis = 30L * 24 * 60 * 60 * 1000;
        return (System.currentTimeMillis() - date.getTime()) > thirtyDaysInMillis;
    }

    public String getTimeAgo() {
        long diff = System.currentTimeMillis() - date.getTime();
        long minutes = diff / (60 * 1000);
        long hours = diff / (60 * 60 * 1000);
        long days = diff / (24 * 60 * 60 * 1000);

        if (minutes < 1) return "только что";
        else if (minutes < 60) return minutes + " мин. назад";
        else if (hours < 24) return hours + " ч. назад";
        else return days + " дн. назад";
    }
}