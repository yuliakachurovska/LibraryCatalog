package service;

import model.Rental;
import model.Resource;
import model.User;
import util.CsvUtil;
import util.XmlUtil;

import java.util.List;

/**
 * Клас-координатор даних.
 * Він знає, ДЕ лежать файли (шляхи), і використовує CsvUtil/XmlUtil,
 * щоб виконати роботу.
 */
public class DataManager {

    private static final String FILE_RESOURCES = "resources/catalog.csv";
    private static final String FILE_USERS = "resources/users.csv";
    private static final String FILE_RENTALS = "resources/rentals.csv";
    private static final String FILE_XML_EXPORT = "resources/library_export.xml";

    public void saveAll(List<Resource> resources, List<User> users, List<Rental> rentals) {
        System.out.println("--- Початок збереження даних ---");
        CsvUtil.saveResources(resources, FILE_RESOURCES);
        CsvUtil.saveUsers(users, FILE_USERS);
        CsvUtil.saveRentals(rentals, FILE_RENTALS);
        System.out.println("--- Дані успішно збережено ---");
    }

    public void exportToXml(List<Resource> resources) {
        XmlUtil.exportCatalog(resources, FILE_XML_EXPORT);
    }

    public List<Resource> loadResources() {
        return CsvUtil.loadResources(FILE_RESOURCES);
    }

    public List<User> loadUsers() {
        return CsvUtil.loadUsers(FILE_USERS);
    }

    public List<Rental> loadRentals() {
        return CsvUtil.loadRentals(FILE_RENTALS);
    }
}