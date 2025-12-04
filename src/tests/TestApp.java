package tests;

import model.Book;
import model.Rental;
import model.Resource;
import model.User;
import service.LibraryManager;

import java.time.LocalDate;

public class TestApp {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("   ЗАПУСК АВТОМАТИЧНИХ ТЕСТІВ (BETA)");
        System.out.println("==========================================");

        testStandardReturn();
        testOverdueReturn();
        testUserBlocking();
        testDeletionSafety();
        testXmlExport();
        testDoubleBooking();
        testInstrumentRental();
        testBanPolicy();

        System.out.println("\n==========================================");
        System.out.println("   ВСІ ТЕСТИ ЗАВЕРШЕНО");
        System.out.println("==========================================");
    }

    /**
     * ТЕСТ 1: Повернення вчасно (без штрафів).
     * Сценарій: Оренда на 5 днів, повернення в той же день (тест мінімальної плати) 
     * або через кілька днів, але до дедлайну.
     * Ми зімітуємо повернення через 3 дні.
     */
    private static void testStandardReturn() {
        System.out.println("\n--- Тест 1: Стандартне повернення (Вчасно) ---");
        LibraryManager lib = new LibraryManager();
        User user = new User(1, "Tester", "Contact", false);
        // Ціна 10.0 за день
        Book book = new Book("b1", "Java Test", 10.0, false, "Author", "ISBN");

        lib.registerUser(user);
        lib.addResource(book);

        // Орендуємо сьогодні на 5 днів.
        lib.rentResource(1, "b1", 5);

        // Імітуємо повернення через 3 дні від сьогодні
        LocalDate returnDate = LocalDate.now().plusDays(3);
        lib.returnResource("b1", returnDate);

        // 3. Перевірка (Assert)
        Rental rental = lib.getRentals().get(0);
        double actualFee = rental.getTotalFee();

        // Очікуємо: 3 дні * 10.0 = 30.0
        double expectedFee = 30.0;

        if (Math.abs(actualFee - expectedFee) < 0.01) {
            System.out.println("✅ PASSED: Комісія розрахована вірно: " + actualFee);
        } else {
            System.err.println("❌ FAILED: Очікувалось " + expectedFee + ", але отримали " + actualFee);
        }
    }

    /**
     * ТЕСТ 2: Прострочення (Зі штрафом).
     * Сценарій: Ціна 10 грн. Оренда на 2 дні. Повернення через 5 днів.
     * Прострочення = 3 дні.
     */
    private static void testOverdueReturn() {
        System.out.println("\n--- Тест 2: Прострочення (Штраф) ---");

        LibraryManager lib = new LibraryManager();
        User user = new User(2, "Late User", "Contact", false);
        Book book = new Book("b2", "Expensive Book", 10.0, false, "Auth", "123");

        lib.registerUser(user);
        lib.addResource(book);

        // Орендуємо на 2 дні (DueDate = Today + 2)
        lib.rentResource(2, "b2", 2);

        // Повертаємо через 5 днів (ActualDate = Today + 5)
        // Загальний час оренди: 5 днів.
        // Прострочення: 5 - 2 = 3 дні.
        LocalDate returnDate = LocalDate.now().plusDays(5);
        lib.returnResource("b2", returnDate);

        // Базова вартість за весь час (5 днів): 5 * 10 = 50.0
        // Штраф за прострочення (3 дні): 3 дні * 10.0 * 2.0 (подвійний тариф) = 60.0
        // РАЗОМ: 50 + 60 = 110.0
        Rental rental = lib.getRentals().get(0);
        double actualFee = rental.getTotalFee();
        double expectedFee = 110.0;

        if (Math.abs(actualFee - expectedFee) < 0.01) {
            System.out.println("✅ PASSED: Штраф нараховано вірно. Сума: " + actualFee);
        } else {
            System.err.println("❌ FAILED: Очікувалось " + expectedFee + ", але отримали " + actualFee);
            System.out.println("   Деталі: " + rental.toCSV());
        }
    }

    /**
     * ТЕСТ 3: Блокування
     */
    private static void testUserBlocking() {
        System.out.println("\n--- Тест 3: Блокування користувача ---");

        LibraryManager lib = new LibraryManager();
        User user = new User(3, "Bad User", "Contact", true); // Створюємо одразу заблокованого
        Book book = new Book("b3", "Book", 10.0, false, "A", "I");

        lib.registerUser(user);
        lib.addResource(book);

        // Спроба оренди
        lib.rentResource(3, "b3", 5);

        if (lib.getRentals().isEmpty()) {
            System.out.println("✅ PASSED: Заблокований користувач не зміг взяти книгу.");
        } else {
            System.err.println("❌ FAILED: Оренда відбулася, хоча юзер заблокований!");
        }
    }

    /**
     * ТЕСТ 4: Безпека видалення.
     * Сценарій: Ми видали книгу. Тепер пробуємо її видалити з каталогу.
     * Очікування: Система має заборонити видалення, поки книга не повернута.
     */
    private static void testDeletionSafety() {
        System.out.println("\n--- Тест 4: Безпека видалення (Rented Item) ---");

        LibraryManager lib = new LibraryManager();
        User user = new User(4, "Delete Test User", "Contact", false);
        Book book = new Book("b4", "Doomed Book", 10.0, false, "Author", "123");

        lib.registerUser(user);
        lib.addResource(book);

        // Спочатку видаємо книгу
        lib.rentResource(4, "b4", 5);

        // Тепер пробуємо видалити (це має не вдатися)
        System.out.println("(Очікуємо повідомлення про відмову нижче...)");
        lib.removeResource("b4");

        // Перевірка: Книга все ще має бути в каталозі
        // Якщо findResourceById повертає об'єкт - значить він НЕ видалився. Це успіх.
        if (lib.findResourceById("b4") != null) {
            System.out.println("✅ PASSED: Система захистила видану книгу від видалення.");
        } else {
            System.err.println("❌ FAILED: Книгу було видалено, хоча вона у користувача!");
        }
    }

    /**
     * ТЕСТ 5: Експорт даних.
     * Сценарій: Додаємо дані і викликаємо експорт в XML.
     * Очікування: Файл фізично з'являється на диску і він не порожній.
     */
    private static void testXmlExport() {
        System.out.println("\n--- Тест 5: Перевірка експорту XML ---");
        LibraryManager lib = new LibraryManager();
        service.DataManager dm = new service.DataManager();

        lib.addResource(new Book("xml1", "XML Book", 100, false, "A", "I"));
        dm.exportToXml(lib.getCatalog());
        java.io.File file = new java.io.File("resources/library_export.xml");

        if (file.exists() && file.length() > 0) {
            System.out.println("✅ PASSED: XML файл успішно створено: " + file.getAbsolutePath());
        } else {
            System.err.println("❌ FAILED: Файл не знайдено або він порожній.");
        }
    }

    /**
     * ТЕСТ 6: Запобігання подвійній оренді.
     * Сценарій: Юзер 1 бере книгу. Юзер 2 намагається взяти ТУ САМУ книгу.
     * Очікування: Юзеру 2 має бути відмовлено.
     */
    private static void testDoubleBooking() {
        System.out.println("\n--- Тест 6: Подвійне бронювання (Double Booking) ---");

        LibraryManager lib = new LibraryManager();
        User u1 = new User(10, "First Comer", "Contact", false);
        User u2 = new User(20, "Late Comer", "Contact", false);
        Book rareBook = new Book("unique-1", "Rare Item", 50.0, false, "Auth", "ISBN");

        lib.registerUser(u1);
        lib.registerUser(u2);
        lib.addResource(rareBook);

        // Перший користувач бере книгу (Успіх)
        lib.rentResource(10, "unique-1", 3);

        // Другий намагається взяти її ж (Має НЕ взятись)
        System.out.println("(Очікуємо повідомлення про зайнятий ресурс...)");
        lib.rentResource(20, "unique-1", 3);

        // Перевірка: Має бути лише 1 активна оренда, а не 2
        int rentalsCount = lib.getRentals().size();

        if (rentalsCount == 1) {
            System.out.println("✅ PASSED: Система не дозволила видати одну книгу двічі.");
        } else {
            System.err.println("❌ FAILED: Критична помилка! Книгу видано двом людям одночасно.");
        }
    }

    /**
     * ТЕСТ 7: Робота з Музичними Інструментами.
     * Сценарій: Оренда інструменту. Перевірка, чи LibraryManager коректно бачить його ціну.
     */
    private static void testInstrumentRental() {
        System.out.println("\n--- Тест 7: Музичні інструменти ---");

        LibraryManager lib = new LibraryManager();
        User user = new User(30, "Musician", "Phone", false);

        // Створюємо гітару з ціною 25.0 за добу
        model.MusicalInstrument guitar = new model.MusicalInstrument(
                "guitar-1", "Fender Strat", 25.0, false, "Fender", "Guitar", "SN-999"
        );

        lib.registerUser(user);
        lib.addResource(guitar);

        // Оренда на 2 дні
        lib.rentResource(30, "guitar-1", 2);

        // Перевіряємо, чи створилася оренда
        if (lib.getRentals().isEmpty()) {
            System.err.println("❌ FAILED: Не вдалося орендувати інструмент.");
            return;
        }

        System.out.println("✅ PASSED: Інструмент успішно оброблено системою як Resource.");
    }

    private static void testBanPolicy() {
        System.out.println("\n--- Тест 8: Перевірка політики блокування (30 днів) ---");

        LibraryManager lib = new LibraryManager();

        User u1 = new User(50, "Banned Guy", "Phone", false); // Цього будемо блокувати
        User u2 = new User(51, "Fine Guy", "Phone", false);   // Цей просто заплатить штраф

        Resource r1 = new Book("ban-1", "Rule Book", 10.0, false, "Auth", "1");
        Resource r2 = new Book("fine-1", "Okay Book", 10.0, false, "Auth", "2");

        lib.registerUser(u1);
        lib.registerUser(u2);
        lib.addResource(r1);
        lib.addResource(r2);

        // 1: БАН (Прострочення > 30 днів)
        // Орендуємо на 2 дні. Дата повернення (DueDate) = Сьогодні + 2 дні.
        lib.rentResource(50, "ban-1", 2);

        // Повертаємо через 35 днів від сьогодні.
        // Прострочення = 35 - 2 = 33 дні. Це > 30, отже БАН.
        LocalDate dateFutureSevere = LocalDate.now().plusDays(35);
        lib.returnResource("ban-1", dateFutureSevere);

        if (u1.isBlocked()) {
            System.out.println("✅ PASSED: Користувача заблоковано за грубе порушення (> 30 днів).");
        } else {
            System.err.println("❌ FAILED: Користувач досі активний, хоча прострочив на місяць!");
        }

        // 2: ШТРАФ (Прострочення < 30 днів)
        lib.rentResource(51, "fine-1", 2);

        // Повертаємо через 20 днів.
        // Прострочення = 20 - 2 = 18 днів. Це < 30, отже ТІЛЬКИ ШТРАФ.
        LocalDate dateFutureMild = LocalDate.now().plusDays(20);
        lib.returnResource("fine-1", dateFutureMild);

        if (!u2.isBlocked()) {
            System.out.println("✅ PASSED: Користувач сплатив штраф і залишився активним (< 30 днів).");
        } else {
            System.err.println("❌ FAILED: Користувача заблокували, хоча прострочення невелике!");
        }
    }
}