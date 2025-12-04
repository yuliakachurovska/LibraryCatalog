package util;

import model.Book;
import model.Resource;
import model.Tool;
import model.Rental;
import model.User;
import model.Record;
import model.MusicalInstrument;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Утилітний клас для роботи з CSV файлами.
 * Всі методи статичні, не потребують створення екземпляра класу.
 */
public class CsvUtil {

    // --- SAVE METHODS ---

    public static void saveResources(List<Resource> resources, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Resource r : resources) {
                writer.println(r.toCSV());
            }
        } catch (IOException e) {
            System.err.println("Помилка запису ресурсів: " + e.getMessage());
        }
    }

    public static void saveUsers(List<User> users, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (User u : users) {
                writer.println(u.toCSV());
            }
        } catch (IOException e) {
            System.err.println("Помилка запису користувачів: " + e.getMessage());
        }
    }

    public static void saveRentals(List<Rental> rentals, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Rental r : rentals) {
                writer.println(r.toCSV());
            }
        } catch (IOException e) {
            System.err.println("Помилка запису оренд: " + e.getMessage());
        }
    }

    // --- LOAD METHODS ---

    public static List<Resource> loadResources(String filename) {
        List<Resource> list = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",");
                // data[0] = TYPE, data[1] = ID, ...
                String type = data[0];
                String id = data[1];
                String title = data[2];
                double fee = Double.parseDouble(data[3]);
                boolean restricted = Boolean.parseBoolean(data[4]);

                if (type.equals("BOOK")) {
                    list.add(new Book(id, title, fee, restricted, data[5], data[6]));
                } else if (type.equals("TOOL")) {
                    list.add(new Tool(id, title, fee, restricted, data[5], data[6]));
                }
                else if (type.equals("RECORD")) {
                    // Формат: RECORD,ID,TITLE,FEE,RESTRICTED,Artist,Genre,Format
                    String artist = data[5];
                    String genre = data[6];
                    String format = data[7];
                    list.add(new Record(id, title, fee, restricted, artist, genre, format));

                } else if (type.equals("INSTRUMENT")) {
                    // Формат: INSTRUMENT,ID,TITLE,FEE,RESTRICTED,Manufacturer,Type,Serial
                    String manufacturer = data[5];
                    String instrumentType = data[6];
                    String serialNumber = data[7];
                    list.add(new MusicalInstrument(id, title, fee, restricted, manufacturer, instrumentType, serialNumber));
                }
            }
        } catch (Exception e) {
            System.err.println("Помилка читання ресурсів: " + e.getMessage());
        }
        return list;
    }

    public static List<User> loadUsers(String filename) {
        List<User> list = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 4) { // Змінили перевірку довжини на 4
                    try {
                        int id = Integer.parseInt(data[0]);
                        String name = data[1];
                        String contact = data[2];
                        // Читаємо нове поле isBlocked (буде data[3])
                        boolean isBlocked = Boolean.parseBoolean(data[3]);

                        list.add(new User(id, name, contact, isBlocked));
                    } catch (NumberFormatException e) {
                        System.err.println("Помилка читання ID користувача: " + data[0]);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Помилка читання юзерів: " + e.getMessage());
        }
        return list;
    }

    public static List<Rental> loadRentals(String filename) {
        List<Rental> list = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] data = line.split(",");
                // Формат: ID, UserID, ResID, Start, Due, Return(or null), Fee
                LocalDate retDate = data[5].equals("null") ? null : LocalDate.parse(data[5]);

                list.add(new Rental(
                        data[0],
                        Integer.parseInt(data[1]),
                        data[2],
                        LocalDate.parse(data[3]),
                        LocalDate.parse(data[4]),
                        retDate,
                        Double.parseDouble(data[6])
                ));
            }
        } catch (Exception e) {
            System.err.println("Помилка читання оренд: " + e.getMessage());
        }
        return list;
    }
}