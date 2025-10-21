package org.example;

import java.util.*;
import java.util.stream.Collectors;

public class BankAccount {
    private String accountNumber;
    private String ownerName;
    private double balance;
    private List<Transaction> transactions;
    private boolean isActive;

    // Банковские реквизиты
    private String bik;
    private String kpp;
    private String correspondentAccount;
    private String bankName;
    private String inn;
    private String bankAddress;

    public BankAccount(String ownerName, String inn) {
        this.accountNumber = generateAccountNumber();
        this.ownerName = ownerName;
        this.balance = 0.0;
        this.transactions = new ArrayList<>();
        this.isActive = true;
        this.inn = inn;

        generateBankDetails();
    }

    public BankAccount(String ownerName, String inn, String accountNumber,
                       String bik, String kpp, String bankName) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = 0.0;
        this.transactions = new ArrayList<>();
        this.isActive = true;
        this.inn = inn;
        this.bik = bik;
        this.kpp = kpp;
        this.bankName = bankName;
        this.correspondentAccount = generateCorrespondentAccount(bik);
        this.bankAddress = "г. Нижний Новгород ул. Покровская";
    }

    private String generateAccountNumber() {
        Random random = new Random();
        return "40702810" + String.format("%011d", Math.abs(random.nextLong() % 100000000000L));
    }

    private void generateBankDetails() {
        Random random = new Random();
        this.bik = "044525" + String.format("%03d", random.nextInt(1000));
        this.kpp = "773643" + String.format("%03d", random.nextInt(1000));
        this.bankName = "ПАО 'Джава Банк'";
        this.correspondentAccount = "30101810400000000225";
        this.bankAddress = "г. Нижний Новгород ул. Покровская";
    }

    private String generateCorrespondentAccount(String bik) {
        return "30101" + bik.substring(bik.length() - 5) + "0000000225";
    }

    public void openAccount(double initialDeposit) {
        if (initialDeposit < 0) {
            throw new IllegalArgumentException("Начальный депозит не может быть отрицательным");
        }
        this.balance = initialDeposit;
        if (initialDeposit > 0) {
            transactions.add(new Transaction("DEPOSIT", initialDeposit, "Открытие счета"));
        }
        this.isActive = true;
    }

    public void deposit(double amount, String description) {
        if (!isActive) {
            throw new IllegalStateException("Счет не активен");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        this.balance += amount;
        transactions.add(new Transaction("DEPOSIT", amount, description));
        System.out.printf("Успешно пополнено: %.2f руб.\n", amount);
        showBalance();
    }

    public void withdraw(double amount, String description) {
        if (!isActive) {
            throw new IllegalStateException("Счет не активен");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Сумма должна быть положительной");
        }
        if (amount > balance) {
            throw new IllegalArgumentException("Недостаточно средств на счете");
        }
        this.balance -= amount;
        transactions.add(new Transaction("WITHDRAWAL", amount, description));
        System.out.printf("Успешно снято: %.2f руб.\n", amount);
        showBalance();
    }

    public void showBalance() {
        System.out.printf("Текущий баланс: %.2f руб.\n", balance);
    }

    public void showTransactions() {
        if (transactions.isEmpty()) {
            System.out.println("Транзакций нет.");
            return;
        }

        System.out.println("\n История ТРАНЗАКЦИЙ ");
        for (int i = 0; i < transactions.size(); i++) {
            System.out.println((i + 1) + ". " + transactions.get(i));
        }
    }
    /*
    Фильтрует транзакции по критериям поиска.
    Поддерживает поиск по типу операции, сумме, дате и текстовому содержимому.
    */
    public List<Transaction> searchTransactions(String type, Double minAmount, Double maxAmount,
                                                Date startDate, Date endDate, String keyword) {
        return transactions.stream()
                .filter(transaction -> type == null || transaction.getType().equalsIgnoreCase(type))
                .filter(transaction -> minAmount == null || transaction.getAmount() >= minAmount)
                .filter(transaction -> maxAmount == null || transaction.getAmount() <= maxAmount)
                .filter(transaction -> startDate == null || !transaction.getDate().before(startDate))
                .filter(transaction -> endDate == null || !transaction.getDate().after(endDate))
                .filter(transaction -> keyword == null ||
                        transaction.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .collect(Collectors.toList());
    }

    public void showBankDetails() {
        System.out.println("\n Банковские РЕКВИЗИТЫ");
        System.out.println("Владелец: " + ownerName);
        System.out.println("ИНН: " + inn);
        System.out.println("Номер счета: " + accountNumber);
        System.out.println("Банк: " + bankName);
        System.out.println("БИК: " + bik);
        System.out.println("КПП: " + kpp);
        System.out.println("Корр. счет: " + correspondentAccount);
        System.out.println("Адрес банка: " + bankAddress);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }
    public double getBalance() { return balance; }
    public List<Transaction> getTransactions() { return transactions; }
    public boolean isActive() { return isActive; }
    public String getBik() { return bik; }
    public String getKpp() { return kpp; }
    public String getCorrespondentAccount() { return correspondentAccount; }
    public String getBankName() { return bankName; }
    public String getInn() { return inn; }
    public String getBankAddress() { return bankAddress; }
}