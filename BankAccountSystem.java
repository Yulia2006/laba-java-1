package org.example;

import java.text.SimpleDateFormat;
import java.util.*;

public class BankAccountSystem {
    private static Scanner sc = new Scanner(System.in);
    private static BankAccount currentAccount = null;
    private static SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
    private static Map<String, BankAccount> accounts = new HashMap<>(); // Хранилище всех счетов для поиска
    private static final String menu[] = new String[]{"\nГЛАВНОЕ МЕНЮ", "1. Открыть счет", "2. Положить деньги",
            "3. Снять деньги ", "4. Показать баланс", "5. Показать историю транзакций", "6. Поиск транзакций",
            "7. Информация о счете", "8. Поиск счета по реквизитам", "9. Реквизиты счета", "0. Выход"};

    public static void main(String[] args) {
        System.out.println("Бансковкая СИСТЕМА");

        while (true) {
            showMainMenu();
            int choice = getIntInput("Выберите действие: ");

            try {
                switch (choice) {
                    case 1:
                        openAccount();
                        break;
                    case 2:
                        depositMoney();
                        break;
                    case 3:
                        withdrawMoney();
                        break;
                    case 4:
                        showBalance();
                        break;
                    case 5:
                        showTransactionHistory();
                        break;
                    case 6:
                        searchTransactions();
                        break;
                    case 7:
                        showAccountInfo();
                        break;
                    case 8:
                        searchAccount();
                        break;
                    case 9:
                        showBankDetails();
                        break;
                    case 0:
                        System.out.println("Выход из системы. До свидания!");
                        return;
                    default:
                        System.out.println("Неверный выбор. Попробуйте снова.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }

            System.out.println();
        }
    }

    private static void showMainMenu() {
        for (String str : menu) {
            System.out.println(str);
        }
    }

    private static void openAccount() {
        System.out.print("Введите ваше имя: ");
        String name = sc.nextLine().trim();

        while (name.isEmpty()) {
            System.out.print("Имя не может быть пустым. Введите ваше имя: ");
            name = sc.nextLine().trim();
        }

        System.out.print("Введите ИНН: ");
        String inn = sc.nextLine().trim();

        while (inn.isEmpty() || !inn.matches("\\d{10,12}")) {
            System.out.print("ИНН должен содержать 10 или 12 цифр. Введите ИНН: ");
            inn = sc.nextLine().trim();
        }

        double initialDeposit = getDoubleInput("Введите начальный депозит (0 если без депозита): ");

        currentAccount = new BankAccount(name, inn);
        currentAccount.openAccount(initialDeposit);

        accounts.put(currentAccount.getAccountNumber(), currentAccount);

        System.out.println("Счет успешно открыт!\n" + "Номер счета: " + currentAccount.getAccountNumber() );
    }

    private static void depositMoney() {
        checkAccountActive();

        double amount = getDoubleInput("Введите сумму для пополнения: ");

        if (amount <= 0) {
            System.out.println("Сумма должна быть положительной");
            return;
        }

        String description = "Пополнение счета";
        currentAccount.deposit(amount, description);
    }

    private static void withdrawMoney() {
        checkAccountActive();

        double amount = getDoubleInput("Введите сумму для снятия: ");

        if (amount <= 0) {
            System.out.println("Сумма должна быть положительной");
            return;
        }

        String description = "Снятие наличных";
        currentAccount.withdraw(amount, description);
    }

    private static void showBalance() {
        checkAccountActive();
        System.out.println("\n Текущий БАЛАНС");
        currentAccount.showBalance();
    }

    private static void showTransactionHistory() {
        checkAccountActive();
        currentAccount.showTransactions();
    }

    private static void searchTransactions() {
        checkAccountActive();

        System.out.println("Поиск ТРАНЗАКЦИЙ");
        System.out.println("Оставьте поле пустым, если параметр не важен");

        System.out.print("Тип (DEPOSIT/WITHDRAWAL): ");
        String type = sc.nextLine().trim().toUpperCase();
        if (type.isEmpty()) type = null;

        if (type != null && !type.equals("DEPOSIT") && !type.equals("WITHDRAWAL")) {
            System.out.println("Неверный тип транзакции. Используйте DEPOSIT или WITHDRAWAL.");
            type = null;
        }

        Double minAmount = getDoubleInputOrNull("Минимальная сумма: ");
        Double maxAmount = getDoubleInputOrNull("Максимальная сумма: ");

        if (minAmount != null && maxAmount != null && minAmount > maxAmount) {
            System.out.println("Минимальная сумма не может быть больше максимальной!");
            Double temp = minAmount;
            minAmount = maxAmount;
            maxAmount = temp;
        }

        Date startDate = getDateInputOrNull("Дата от (дд.мм.гггг): ");
        Date endDate = getDateInputOrNull("Дата до (дд.мм.гггг): ");

        if (startDate != null && endDate != null && startDate.after(endDate)) {
            System.out.println("Начальная дата не может быть позже конечной");
            Date temp = startDate;
            startDate = endDate;
            endDate = temp;
        }

        System.out.print("Ключевое слово в описании: ");
        String keyword = sc.nextLine().trim();
        if (keyword.isEmpty()) keyword = null;

        List<Transaction> results = currentAccount.searchTransactions(type, minAmount, maxAmount,
                startDate, endDate, keyword);

        if (results.isEmpty()) {
            System.out.println("Транзакции не найдены.");
        } else {
            System.out.println("\n Результатф поиска");
            for (int i = 0; i < results.size(); i++) {
                System.out.println((i + 1) + ". " + results.get(i));
            }
            System.out.println("Найдено транзакций: " + results.size());
        }
    }

    private static void showAccountInfo() {
        if (currentAccount == null) {
            System.out.println("Счет не открыт!");
            return;
        }

        System.out.println("\n Информация о счете");
        System.out.println("Владелец: " + currentAccount.getOwnerName());
        System.out.println("ИНН: " + currentAccount.getInn());
        System.out.println("Номер счета: " + currentAccount.getAccountNumber());
        System.out.printf("Баланс: %.2f руб.\n", currentAccount.getBalance());
        System.out.println("Статус: " + (currentAccount.isActive() ? "Активен" : "Неактивен"));
        System.out.println("Количество транзакций: " + currentAccount.getTransactions().size());
        if (!currentAccount.getTransactions().isEmpty()) {
            Date openDate = currentAccount.getTransactions().get(0).getDate();
            System.out.println("Дата открытия: " + sdf.format(openDate));
        }
    }

    private static void searchAccount() {
        System.out.println("\n Поиск счета ");
        System.out.println("1. По номеру счета");
        System.out.println("2. По ИНН владельца");
        System.out.println("3. По БИК банка");
        System.out.println("4. По КПП");
        System.out.println("5. По имени владельца");

        int searchType = getIntInput("Выберите тип поиска: ");

        System.out.print("Введите значение для поиска: ");
        String searchValue = sc.nextLine().trim();

        List<BankAccount> results = new ArrayList<>();

        switch (searchType) {
            case 1:
                BankAccount account = accounts.get(searchValue);
                if (account != null) {
                    results.add(account);
                }
                break;
            case 2:
                results = new ArrayList<>(accounts.values().stream()
                        .filter(acc -> searchValue.equals(acc.getInn()))
                        .toList());
                break;
            case 3:
                results = new ArrayList<>(accounts.values().stream()
                        .filter(acc -> searchValue.equals(acc.getBik()))
                        .toList());
                break;
            case 4:
                results = new ArrayList<>(accounts.values().stream()
                        .filter(acc -> searchValue.equals(acc.getKpp()))
                        .toList());
                break;
            case 5:
                results = new ArrayList<>(accounts.values().stream()
                        .filter(acc -> acc.getOwnerName().toLowerCase().contains(searchValue.toLowerCase()))
                        .toList());
                break;
            default:
                System.out.println("Неверный тип поиска.");
                return;
        }

        if (results.isEmpty()) {
            System.out.println("Счета не найдены.");
        } else {
            System.out.println("\n Результаты поиска");
            for (int i = 0; i < results.size(); i++) {
                BankAccount acc = results.get(i);
                System.out.println((i + 1) + ". " + acc.getOwnerName() +
                        " | Счет: " + acc.getAccountNumber() +
                        " | Баланс: " + String.format("%.2f", acc.getBalance()) + " руб.");
            }

            if (results.size() == 1) {
                System.out.print("Найден 1 счет. Сделать его текущим? (да/нет): ");
                String response = sc.nextLine().trim();
                if (response.equalsIgnoreCase("да")) {
                    currentAccount = results.get(0);
                    System.out.println("Текущий счет изменен.");
                }
            } else {
                System.out.print("Введите номер счета для работы (0 - отмена): ");
                int accountChoice = getIntInput("");
                if (accountChoice > 0 && accountChoice <= results.size()) {
                    currentAccount = results.get(accountChoice - 1);
                    System.out.println("Текущий счет изменен.");
                }
            }
        }
    }

    private static void showBankDetails() {
        checkAccountActive();
        currentAccount.showBankDetails();
    }

    private static void checkAccountActive() {
        if (currentAccount == null) {
            throw new IllegalStateException("Счет не открыт!");
        }
        if (!currentAccount.isActive()) {
            throw new IllegalStateException("Счет не активен!");
        }
    }

    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = sc.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число.");
            }
        }
    }

    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                String input = sc.nextLine().trim();
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число.");
            }
        }
    }

    private static Double getDoubleInputOrNull(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) return null;
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число или оставьте пустым.");
            }
        }
    }

    private static Date getDateInputOrNull(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            if (input.isEmpty()) return null;
            try {
                if (!input.matches("\\d{2}\\.\\d{2}\\.\\d{4}")) {
                    throw new IllegalArgumentException("Неверный формат даты");
                }
                return sdf.parse(input);
            } catch (Exception e) {
                System.out.println("Ошибка: введите дату в формате дд.мм.гггг или оставьте пустым.");
            }
        }
    }
}