import model.Book;
import model.Resource;
import model.Tool;
import model.User;
import service.DataManager;
import service.LibraryManager;
import model.Record;
import model.MusicalInstrument;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Головний клас програми.
 * Відповідає за взаємодію з користувачем (Console UI) та ініціалізацію системи.
 */
public class Main {

    private static final LibraryManager libManager = new LibraryManager();
    private static final DataManager dataManager = new DataManager();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("   ВІТАЄМО В СИСТЕМІ УПРАВЛІННЯ БІБЛІОТЕКОЮ");
        System.out.println("==========================================");

        loadInitialData();
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Ваш вибір > ");

            String choice = scanner.next();
            scanner.nextLine();

            switch (choice) {
                case "1": showCatalog(); break;
                case "2": showUsers(); break;
                case "3": showRentals(); break;
                case "4": addNewResource(); break;
                case "5": registerNewUser(); break;
                case "6": manageBlockStatus(); break;
                case "7": rentItem(); break;
                case "8": returnItem(); break;
                case "9": removeItem(); break;
                case "10": saveAndExit(); running = false; break;
                case "11": exportToXml(); break;
                default:
                    System.out.println("Невірний вибір. Спробуйте ще раз.");
            }

            if (running) {
                System.out.println("\nНатисніть Enter, щоб продовжити...");
                scanner.nextLine();
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--- ГОЛОВНЕ МЕНЮ ---");
        System.out.println("1. Показати каталог (Книги, Платівки, Робочі або Музичні Інструменти)");
        System.out.println("2. Показати користувачів");
        System.out.println("3. Журнал активних оренд");
        System.out.println("4. Додати новий ресурс (Console Input)");
        System.out.println("5. Зареєструвати користувача");
        System.out.println("6. БЛОКУВАТИ/РОЗБЛОКУВАТИ користувача");
        System.out.println("7. ВИДАТИ ресурс (Оренда)");
        System.out.println("8. ПОВЕРНУТИ ресурс");
        System.out.println("9. ВИДАЛИТИ ресурс з каталогу");
        System.out.println("10. Зберегти (CSV) та Вийти");
        System.out.println("11. Експортувати каталог в XML");
        System.out.println("--------------------");
    }

    private static void loadInitialData() {
        System.out.println("Завантаження даних...");
        // Завантажуємо списки з файлів і додаємо їх в LibraryManager
        // getCatalog() повертає посилання на список, тому ми можемо робити addAll
        libManager.getCatalog().addAll(dataManager.loadResources());
        libManager.getUsers().addAll(dataManager.loadUsers());
        libManager.getRentals().addAll(dataManager.loadRentals());
        System.out.println("Система готова до роботи.");
    }

    private static void showCatalog() {
        System.out.println("\n--- Каталог Ресурсів ---");
        if (libManager.getCatalog().isEmpty()) {
            System.out.println("Каталог порожній.");
        } else {
            for (Resource r : libManager.getCatalog()) {
                System.out.println(r);
            }
        }
    }

    private static void showUsers() {
        System.out.println("\n--- Список Користувачів ---");
        for (User u : libManager.getUsers()) {
            System.out.println(u);
        }
    }

    private static void showRentals() {
        System.out.println("\n--- Журнал Транзакцій ---");
        libManager.getRentals().forEach(System.out::println);
    }

    private static void removeItem() {
        System.out.println("\n--- Видалення Ресурсу ---");
        System.out.print("Введіть ID ресурсу для видалення: ");
        String resId = scanner.next();
        libManager.removeResource(resId);
    }

    private static void addNewResource() {
        System.out.println("\nЩо додаємо?");
        System.out.println("1 - Книга");
        System.out.println("2 - Інструмент (робочий)");
        System.out.println("3 - Платівка (Record)");
        System.out.println("4 - Музичний Інструмент");
        System.out.print("> ");
        String type = scanner.next();

        Resource newResource = null;

        if (type.equals("1")) {
            newResource = new Book();
        } else if (type.equals("2")) {
            newResource = new Tool();
        } else if (type.equals("3")) {
            newResource = new Record();
        } else if (type.equals("4")) {
            newResource = new MusicalInstrument();
        } else {
            System.out.println("Скасовано.");
            return;
        }

        newResource.inputData(scanner);
        libManager.addResource(newResource);
    }

    private static void registerNewUser() {
        User newUser = new User();
        newUser.inputData(scanner);
        libManager.registerUser(newUser);
    }

    private static void rentItem() {
        System.out.println("\n--- Оформлення Оренди ---");
        System.out.print("Введіть ID користувача: ");
        if (scanner.hasNextInt()) {
            int userId = scanner.nextInt();
            System.out.print("Введіть ID ресурсу (String): ");
            String resId = scanner.next();
            System.out.print("На скільки днів: ");
            int days = scanner.nextInt();

            libManager.rentResource(userId, resId, days);
        } else {
            System.out.println("Помилка вводу числа.");
            scanner.next(); // очистка
        }
    }

    private static void returnItem() {
        System.out.println("\n--- Повернення Ресурсу (Тестовий режим) ---");
        System.out.print("Введіть ID ресурсу, який повертають: ");
        String resId = scanner.next();

        System.out.print("Введіть дату повернення (формат YYYY-MM-DD): ");
        String dateString = scanner.next();

        try {
            LocalDate actualDate = LocalDate.parse(dateString);
            libManager.returnResource(resId, actualDate);

        } catch (DateTimeParseException e) {
            System.out.println("Помилка: Невірний формат дати. Будь ласка, використовуйте YYYY-MM-DD (наприклад, 2025-11-30).");
        }
    }

    private static void saveAndExit() {
        System.out.println("\nЗбереження даних...");
        dataManager.saveAll(libManager.getCatalog(), libManager.getUsers(), libManager.getRentals());
        System.out.println("До побачення!");
    }

    private static void exportToXml() {
        System.out.println("\nЕкспорт каталогу в XML...");
        dataManager.exportToXml(libManager.getCatalog());
    }

    private static void manageBlockStatus() {
        System.out.println("\n--- Керування статусом користувача ---");
        System.out.print("Введіть ID користувача: ");
        if (scanner.hasNextInt()) {
            int userId = scanner.nextInt();
            System.out.println("Що робити?");
            System.out.println("1 - Блокувати");
            System.out.println("2 - Розблокувати");
            System.out.print("> ");
            String choice = scanner.next();

            boolean shouldBlock;
            if (choice.equals("1")) {
                shouldBlock = true;
            } else if (choice.equals("2")) {
                shouldBlock = false;
            } else {
                System.out.println("Невірний вибір. Скасовано.");
                return;
            }

            libManager.setBlockStatus(userId, shouldBlock);
        } else {
            System.out.println("Помилка вводу ID (потрібне число).");
            scanner.next();
        }
    }
}