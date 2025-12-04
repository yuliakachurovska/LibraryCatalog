package service;

import model.Resource;
import model.Rental;
import model.User;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

/**
 * Клас-менеджер, що реалізує основну бізнес-логіку бібліотеки.
 * Зберігає списки ресурсів, користувачів та транзакцій.
 */
public class LibraryManager {
    private List<Resource> catalog;
    private List<User> users;
    private List<Rental> rentals;
    private static final String ADMIN_PASSWORD = "admin"; // Пароль адміністратора

    public LibraryManager() {
        this.catalog = new ArrayList<>();
        this.users = new ArrayList<>();
        this.rentals = new ArrayList<>();
    }


    public void addResource(Resource resource) {
        catalog.add(resource);
        System.out.println("Ресурс додано: " + resource.getTitle());
    }

    public void registerUser(User user) {
        users.add(user);
        System.out.println("Користувача зареєстровано: " + user.getName());
    }

    //Основна логіка: ОРЕНДА

    /**
     * Спроба видати ресурс користувачу.
     * @param userId ID користувача
     * @param resourceId ID ресурсу
     * @param days термін оренди
     */
    public void rentResource(int userId, String resourceId, int days) {
        // 1. Пошук користувача
        User user = findUserById(userId);
        if (user == null) {
            System.out.println("Помилка: Користувача з ID " + userId + " не знайдено.");
            return;
        }

        // 2. Перевірка блокування
        if (user.isBlocked()) {
            System.out.println("ВІДМОВА: Користувач " + user.getName() + " ЗАБЛОКОВАНИЙ і не може брати ресурси.");
            return;
        }

        // 3. Пошук ресурсу
        Resource resource = findResourceById(resourceId);
        if (resource == null) {
            System.out.println("Помилка: Ресурс з ID " + resourceId + " не знайдено.");
            return;
        }

        // 4. Перевірка доступності (чи не виданий він комусь іншому)
        if (isResourceRented(resourceId)) {
            System.out.println("Відмова: Ресурс зараз знаходиться у іншого клієнта.");
            return;
        }

        // 5. Перевірка обмежень доступу
        if (resource.isRestricted()) {
            System.out.println("ВІДМОВА: Ресурс обмежений. Потрібне перевизначення адміністратора.");

            // Створюємо тимчасовий Scanner для читання паролю тут
            Scanner tempScanner = new Scanner(System.in);

            System.out.print("Введіть пароль адміністратора для перевизначення: ");
            String inputPassword = tempScanner.next();

            if (!inputPassword.equals(ADMIN_PASSWORD)) {
                System.out.println("Невірний пароль. Видача заборонена.");
                return;
            }
            System.out.println("Пароль адміністратора прийнято. Оренда дозволена.");
        }

        // 6. Створення транзакції (виконується, лише якщо перевизначення успішне)
        String rentalId = UUID.randomUUID().toString().substring(0, 8);
        Rental newRental = new Rental(rentalId, userId, resourceId, LocalDate.now(), days);

        rentals.add(newRental);
        System.out.println("Успіх! Оренда оформлена. Повернути до: " + newRental.getDueDate());
    }

    //Основна логіка: ПОВЕРНЕННЯ

    /**
     * Повернення ресурсу в бібліотеку.
     * @param resourceId ID ресурсу, який повертають
     */
    public void returnResource(String resourceId, LocalDate actualReturnDate) {
        // 1. Знаходимо АКТИВНУ оренду
        Rental activeRental = null;
        for (Rental r : rentals) {
            if (r.getResourceId().equals(resourceId) && r.isActive()) {
                activeRental = r;
                break;
            }
        }

        if (activeRental == null) {
            System.out.println("Помилка: Цей ресурс не числиться як виданий.");
            return;
        }

        // 2. Знаходимо ресурс
        Resource resource = findResourceById(resourceId);

        // 3. Закриваємо оренду
        activeRental.closeRental(actualReturnDate, resource.getBaseFee());

        System.out.println("Ресурс успішно повернуто.");
        System.out.println("До сплати: " + activeRental.getTotalFee());

        // --- ЛОГІКА ПОКАРАННЯ ---

        // Перевіряємо, чи було прострочення
        if (actualReturnDate.isAfter(activeRental.getDueDate())) {
            // Рахуємо, на скільки днів запізнився
            long overdueDays = java.time.temporal.ChronoUnit.DAYS.between(activeRental.getDueDate(), actualReturnDate);

            System.out.println("УВАГА: Прострочення склало " + overdueDays + " днів.");

            // Якщо прострочення більше 30 днів -> БЛОКУВАННЯ
            if (overdueDays > 30) {
                User user = findUserById(activeRental.getUserId());
                if (user != null) {
                    user.setBlocked(true);
                    System.out.println("КОРИСТУВАЧА ЗАБЛОКОВАНО: Грубе порушення термінів (понад місяць).");
                }
            } else {
                System.out.println("Ви отримали штраф, але ваш акаунт активний. Намагайтеся повертати вчасно.");
            }
        }
    }


    /**
     * Видаляє ресурс з каталогу за його ID.
     * Перед видаленням перевіряє, чи не зданий ресурс в оренду.
     * @param resourceId ID ресурсу для видалення
     */
    public void removeResource(String resourceId) {
        // 1. Перевірка, чи ресурс не знаходиться в активній оренді
        if (isResourceRented(resourceId)) {
            System.out.println("Відмова: Ресурс " + resourceId + " зараз знаходиться в активній оренді і не може бути видалений.");
            return;
        }

        // 2. Пошук і видалення
        // Використовуємо метод removeIf для ефективного видалення
        boolean removed = catalog.removeIf(r -> r.getId().equalsIgnoreCase(resourceId));

        if (removed) {
            System.out.println("Успіх! Ресурс з ID " + resourceId + " видалено з каталогу.");
        } else {
            System.out.println("Помилка: Ресурс з ID " + resourceId + " не знайдено.");
        }
    }

    /**
     * Блокує або розблоковує користувача за ID.
     * @param userId ID користувача
     * @param shouldBlock true для блокування, false для розблокування
     */
    public void setBlockStatus(int userId, boolean shouldBlock) {
        User user = findUserById(userId);
        if (user != null) {
            user.setBlocked(shouldBlock);
            String action = shouldBlock ? "ЗАБЛОКОВАНО" : "РОЗБЛОКОВАНО";
            System.out.println("Успіх! Користувача " + user.getName() + " (" + userId + ") " + action + ".");
        } else {
            System.out.println("Помилка: Користувача з ID " + userId + " не знайдено.");
        }
    }

    private User findUserById(int id) {
        for (User u : users) {
            if (u.getId() == id) return u;
        }
        return null;
    }

    public Resource findResourceById(String id) {
        for (Resource r : catalog) {
            if (r.getId().equals(id)) return r;
        }
        return null;
    }

    private boolean isResourceRented(String resourceId) {
        for (Rental r : rentals) {
            // Якщо ID співпадає І оренда ще активна (нема дати повернення)
            if (r.getResourceId().equals(resourceId) && r.isActive()) {
                return true;
            }
        }
        return false;
    }

    public List<Resource> getCatalog() { return catalog; }
    public List<User> getUsers() { return users; }
    public List<Rental> getRentals() { return rentals; }
}