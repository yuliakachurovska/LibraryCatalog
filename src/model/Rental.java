package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

/**
 * Клас, що описує факт оренди (Транзакція).
 * Зв'язує User та Resource через їх ID.
 */
public class Rental {
    private String rentalId;
    private int userId;
    private String resourceId;

    private LocalDate rentDate;      // Дата видачі
    private LocalDate dueDate;       // Дата планового повернення
    private LocalDate returnDate;    // Дата реального повернення (null, якщо ще не повернули)

    private double totalFee;         // Підсумкова вартість (розраховується при закритті)

    // Конструктор для створення нової оренди
    public Rental(String rentalId, int userId, String resourceId, LocalDate rentDate, int daysToRent) {
        this.rentalId = rentalId;
        this.userId = userId;
        this.resourceId = resourceId;
        this.rentDate = rentDate;
        this.dueDate = rentDate.plusDays(daysToRent);
        this.returnDate = null; // Ще не повернули
        this.totalFee = 0.0;
    }

    // Конструктор повний (для відновлення з файлу/бази)
    public Rental(String rentalId, int userId, String resourceId, LocalDate rentDate, LocalDate dueDate, LocalDate returnDate, double totalFee) {
        this.rentalId = rentalId;
        this.userId = userId;
        this.resourceId = resourceId;
        this.rentDate = rentDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.totalFee = totalFee;
    }

    /**
     * Метод закриття оренди.
     * Розраховує вартість та штрафи.
     * * @param actualReturnDate дата повернення
     * @param dailyPrice ціна ресурсу за добу (беремо з об'єкта Resource)
     */
    public void closeRental(LocalDate actualReturnDate, double dailyPrice) {
        this.returnDate = actualReturnDate;

        // 1. Рахуємо дні фактичного користування
        long daysUsed = ChronoUnit.DAYS.between(rentDate, actualReturnDate);
        if (daysUsed == 0) daysUsed = 1; // Мінімум 1 день

        // Базова ціна
        double cost = daysUsed * dailyPrice;

        // 2. Перевірка на прострочення (Штраф)
        if (actualReturnDate.isAfter(dueDate)) {
            long overdueDays = ChronoUnit.DAYS.between(dueDate, actualReturnDate);
            // Штраф: подвійний тариф за кожен прострочений день
            double fine = overdueDays * dailyPrice * 2.0;
            cost += fine;
            System.out.println("!!! УВАГА: Прострочення " + overdueDays + " днів. Нараховано штраф: " + fine);
        }

        this.totalFee = cost;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    //Методи для CSV
    public String toCSV() {
        // Формат: rentalID,userId,resourceId,rentDate,dueDate,returnDate,fee
        return String.join(",",
                rentalId,
                String.valueOf(userId),
                resourceId,
                rentDate.toString(),
                dueDate.toString(),
                (returnDate == null ? "null" : returnDate.toString()),
                String.valueOf(totalFee)
        );
    }

    // Getters
    public String getRentalId() { return rentalId; }
    public int getUserId() { return userId; }
    public String getResourceId() { return resourceId; }
    public LocalDate getDueDate() { return dueDate; }
    public double getTotalFee() { return totalFee; }

    @Override
    public String toString() {
        String status = isActive() ? "[ACTIVE]" : "[CLOSED]";
        return String.format("%s Rental %s: User %d -> Resource %s | Due: %s | Fee: %.2f",
                status, rentalId, userId, resourceId, dueDate, totalFee);
    }
}