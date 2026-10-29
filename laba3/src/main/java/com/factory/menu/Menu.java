package com.factory.menu;

import com.factory.io.EncFileHandler;
import com.factory.io.JsonFileHandler;
import com.factory.io.TxtFileHandler;
import com.factory.io.XmlFileHandler;
import com.factory.io.XmlStaxFileHandler;
import com.factory.model.Truck;
import com.factory.storage.ListStorage;
import com.factory.storage.MapStorage;
import com.factory.util.Archiver;
import com.factory.util.Encryptor;
import com.factory.util.Validator;

import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class Menu {
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd.MM.yyyy");
    private static final String TXT_FILE = "trucks.txt";
    private static final String XML_FILE = "trucks.xml";
    private static final String JSON_FILE = "trucks.json";
    private static final String ENC_FILE = "trucks.enc";
    private static final String ZIP_FILE = "trucks.zip";
    private static final String ADMIN_PASSWORD_HASH = "21232f297a57a5a743894a0e4a801fc3";

    private final ListStorage listStorage;
    private final MapStorage mapStorage;
    private final Scanner scanner = new Scanner(System.in);

    public Menu(ListStorage listStorage, MapStorage mapStorage) {
        this.listStorage = listStorage;
        this.mapStorage = mapStorage;
    }

    public void show() {
        System.out.print("Пароль администратора: ");
        String password = scanner.nextLine();
        if (!Encryptor.md5(password).equals(ADMIN_PASSWORD_HASH)) {
            System.out.println("Неверный пароль");
            return;
        }
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1":
                        addTruck();
                        break;
                    case "2":
                        editTruck();
                        break;
                    case "3":
                        deleteTruck();
                        break;
                    case "4":
                        listStorage.printAll();
                        break;
                    case "5":
                        mapStorage.printAll();
                        break;
                    case "6":
                        sortMenu();
                        break;
                    case "7":
                        saveTxt();
                        break;
                    case "8":
                        loadTxt();
                        break;
                    case "9":
                        saveXml();
                        break;
                    case "10":
                        loadXml();
                        break;
                    case "11":
                        saveJson();
                        break;
                    case "12":
                        loadJson();
                        break;
                    case "13":
                        saveEnc();
                        break;
                    case "14":
                        loadEnc();
                        break;
                    case "15":
                        archiveData();
                        break;
                    case "0":
                        System.out.println("Выход.");
                        return;
                    default:
                        System.out.println("Неверный выбор");
                }
            } catch (Exception e) {
                System.err.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println("\n========== ФАБРИКА ГРУЗОВИКОВ ==========");
        System.out.println("1. Добавить грузовик");
        System.out.println("2. Редактировать грузовик");
        System.out.println("3. Удалить грузовик");
        System.out.println("4. Вывести (List)");
        System.out.println("5. Вывести (Map)");
        System.out.println("6. Сортировка");
        System.out.println("7. Сохранить в TXT");
        System.out.println("8. Загрузить из TXT");
        System.out.println("9. Сохранить в XML (DOM/StAX)");
        System.out.println("10. Загрузить из XML (DOM/StAX)");
        System.out.println("11. Сохранить в JSON");
        System.out.println("12. Загрузить из JSON");
        System.out.println("13. Сохранить в .enc");
        System.out.println("14. Загрузить из .enc");
        System.out.println("15. Архивировать данные (zip)");
        System.out.println("0. Выход");
        System.out.print("Выбор: ");
    }

    private void addTruck() {
        Truck t = readTruckFromConsole(null);
        if (t == null)
            return;
        listStorage.add(t);
        mapStorage.add(t);
        System.out.println("Добавлено: " + t);
    }

    private void editTruck() {
        System.out.print("ID для редактирования: ");
        int id = parseInt(scanner.nextLine(), -1);
        if (id < 0) {
            System.out.println("Неверный ID");
            return;
        }
        Truck existing = listStorage.findById(id);
        if (existing == null) {
            System.out.println("Не найдено");
            return;
        }
        System.out.println("Текущий: " + existing);
        Truck updated = readTruckFromConsole(existing);
        if (updated == null)
            return;
        listStorage.update(updated);
        mapStorage.update(updated);
        System.out.println("Обновлено: " + updated);
    }

    private void deleteTruck() {
        System.out.print("ID для удаления: ");
        int id = parseInt(scanner.nextLine(), -1);
        if (id < 0) {
            System.out.println("Неверный ID");
            return;
        }
        if (listStorage.findById(id) == null) {
            System.out.println("Не найдено");
            return;
        }
        listStorage.delete(id);
        mapStorage.delete(id);
        System.out.println("Удалён id=" + id);
    }

    private Truck readTruckFromConsole(Truck existing) {
        Truck t = new Truck();
        try {
            if (existing != null) {
                t.setId(existing.getId());
                System.out.println("(Enter — оставить текущее)");
            } else {
                int newId = generateNewId();
                System.out.print("ID [" + newId + "]: ");
                String s = scanner.nextLine().trim();
                t.setId(s.isEmpty() ? newId : Integer.parseInt(s));
            }
            t.setType(readString("Тип", existing == null ? null : existing.getType()));
            t.setModel(readString("Модель", existing == null ? null : existing.getModel()));
            t.setEnginePower(readDouble("Мощность", existing == null ? null : existing.getEnginePower()));
            t.setMaxSpeed(readInt("Макс. скорость", existing == null ? null : existing.getMaxSpeed()));
            t.setProductionDate(readDate("Дата выпуска (dd.MM.yyyy)",
                    existing == null ? null : existing.getProductionDate()));
            t.setPrice(readDouble("Цена", existing == null ? null : existing.getPrice()));
            return t;
        } catch (Exception e) {
            System.err.println("Ошибка ввода: " + e.getMessage());
            return null;
        }
    }

    private int generateNewId() {
        int max = 0;
        for (Truck t : listStorage.getAll())
            if (t.getId() > max)
                max = t.getId();
        return max + 1;
    }

    private String askFileName(String label, String defaultName) {
        System.out.print(label + " [" + defaultName + "]: ");
        String s = scanner.nextLine().trim();
        return s.isEmpty() ? defaultName : s;
    }

    private String readString(String label, String current) {
        while (true) {
            System.out.print(label + (current != null ? " [" + current + "]" : "") + ": ");
            String s = scanner.nextLine().trim();
            if (s.isEmpty() && current != null)
                return current;
            if (Validator.isNotBlank(s))
                return s;
            System.out.println("Поле не может быть пустым");
        }
    }

    private double readDouble(String label, Double cur) {
        while (true) {
            System.out.print(label + (cur != null ? " [" + cur + "]" : "") + ": ");
            String s = scanner.nextLine().trim();
            if (s.isEmpty() && cur != null)
                return cur;
            if (Validator.isPositiveDouble(s))
                return Double.parseDouble(s);
            System.out.println("Введите положительное число");
        }
    }

    private int readInt(String label, Integer cur) {
        while (true) {
            System.out.print(label + (cur != null ? " [" + cur + "]" : "") + ": ");
            String s = scanner.nextLine().trim();
            if (s.isEmpty() && cur != null)
                return cur;
            if (Validator.isPositiveInt(s))
                return Integer.parseInt(s);
            System.out.println("Введите целое положительное число");
        }
    }

    private Date readDate(String label, Date cur) {
        while (true) {
            System.out.print(label + (cur != null ? " [" + SDF.format(cur) + "]" : "") + ": ");
            String s = scanner.nextLine().trim();
            if (s.isEmpty() && cur != null)
                return cur;
            if (Validator.isValidDate(s)) {
                try {
                    return SDF.parse(s);
                } catch (Exception ignored) {
                }
            }
            System.out.println("Введите дату dd.MM.yyyy");
        }
    }

    private void sortMenu() {
        System.out.println("1-цена, 2-мощность, 3-скорость, 4-дата, 5-id");
        String c = scanner.nextLine().trim();
        Comparator<Truck> cmp;
        switch (c) {
            case "1":
                cmp = Comparator.comparingDouble(Truck::getPrice);
                break;
            case "2":
                cmp = Comparator.comparingDouble(Truck::getEnginePower);
                break;
            case "3":
                cmp = Comparator.comparingInt(Truck::getMaxSpeed);
                break;
            case "4":
                cmp = Comparator.comparing(Truck::getProductionDate,
                        Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "5":
                cmp = Comparator.comparingInt(Truck::getId);
                break;
            default:
                System.out.println("Неверный выбор");
                return;
        }
        List<Truck> list = listStorage.getAll();
        list.sort(cmp);
        list.forEach(System.out::println);
    }

    private void saveTxt() {
        String file = askFileName("Имя файла для TXT", TXT_FILE);
        TxtFileHandler.writeToFile(file, listStorage.getAll());
        System.out.println("Сохранено в " + file);
    }

    private void loadTxt() {
        reloadStorages(TxtFileHandler.readFromFile(TXT_FILE));
    }

    private void saveXml() throws Exception {
        String tech = askXmlTechnology();
        if (tech == null)
            return;
        String file = askFileName("Имя файла для XML", XML_FILE);
        if ("stax".equals(tech))
            XmlStaxFileHandler.writeToXmlStax(file, listStorage.getAll());
        else
        XmlFileHandler.writeToXml(file, listStorage.getAll());
        System.out.println("Сохранено в " + file);
    }

    private void loadXml() throws Exception {
        String tech = askXmlTechnology();
        if (tech == null)
            return;
        List<Truck> loaded = "stax".equals(tech)
                ? XmlStaxFileHandler.readFromXmlStax(XML_FILE)
                : XmlFileHandler.readFromXml(XML_FILE);
        reloadStorages(loaded);
    }

    private String askXmlTechnology() {
        System.out.println("Выберите технологию для работы с XML:");
        System.out.println("1. DOM (XmlFileHandler)");
        System.out.println("2. StAX (XmlStaxFileHandler)");
        System.out.print("Выбор: ");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                return "dom";
            case "2":
                return "stax";
            default:
                System.out.println("Неверный выбор");
                return null;
        }
    }

    private void saveJson() throws Exception {
        String file = askFileName("Имя файла для JSON", JSON_FILE);
        JsonFileHandler.writeToJson(file, listStorage.getAll());
        System.out.println("Сохранено в " + file);
    }

    private void loadJson() throws Exception {
        reloadStorages(JsonFileHandler.readFromJson(JSON_FILE));
    }

    private void reloadStorages(List<Truck> trucks) {
        listStorage.clear();
        mapStorage.clear();
        trucks.forEach(t -> {
            listStorage.add(t);
            mapStorage.add(t);
        });
        System.out.println("Загружено: " + trucks.size());
    }

    private void saveEnc() throws Exception {
        String file = askFileName("Имя файла для .enc", ENC_FILE);
        EncFileHandler.writeToEnc(file, listStorage.getAll());
        System.out.println("Сохранено в " + file);
    }

    private void loadEnc() throws Exception {
        reloadStorages(EncFileHandler.readFromEnc(ENC_FILE));
    }

    private void archiveData() throws Exception {
        String file = askFileName("Имя файла для TXT", TXT_FILE);
        String zip = askFileName("Имя архива", ZIP_FILE);
        TxtFileHandler.writeToFile(file, listStorage.getAll());
        Archiver.zipFile(file, zip);
        System.out.println("Архив: " + zip);
    }

    private int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }
}