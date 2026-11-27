package com.factory.menu;

import com.factory.builder.ConcreteTruckBuilder;
import com.factory.builder.TruckBuilder;
import com.factory.builder.TruckDirector;
import com.factory.io.DataFileManager;
import com.factory.io.DataFileManager.DataFormat;
import com.factory.model.Truck;
import com.factory.storage.ListStorage;
import com.factory.storage.MapStorage;
import com.factory.util.Encryptor;
import com.factory.util.Validator;

import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class Menu {
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd.MM.yyyy");
    private static final String TXT_FILE = DataFileManager.DEFAULT_FILE;
    private static final String ZIP_FILE = "trucks.zip";
    private static final String ADMIN_PASSWORD_HASH = "21232f297a57a5a743894a0e4a801fc3"; // admin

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
                        saveData();
                        break;
                    case "8":
                        loadData();
                        break;
                    case "9":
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
        System.out.println("7. Сохранить в файл (выбор формата)");
        System.out.println("8. Загрузить из файла (выбор формата)");
        System.out.println("9. Архивировать данные (zip)");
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
        try {
            int id;
            if (existing != null) {
                id = existing.getId();
                System.out.println("(Enter — оставить текущее)");
            } else {
                int newId = generateNewId();
                System.out.print("ID [" + newId + "]: ");
                String s = scanner.nextLine().trim();
                id = s.isEmpty() ? newId : Integer.parseInt(s);
            }
            String type = readString("Тип", existing == null ? null : existing.getType());
            String model = readString("Модель", existing == null ? null : existing.getModel());
            double enginePower = readDouble("Мощность", existing == null ? null : existing.getEnginePower());
            int maxSpeed = readInt("Макс. скорость", existing == null ? null : existing.getMaxSpeed());
            Date productionDate = readDate("Дата выпуска (dd.MM.yyyy)",
                    existing == null ? null : existing.getProductionDate());
            double price = readDouble("Цена", existing == null ? null : existing.getPrice());

            TruckBuilder builder = new ConcreteTruckBuilder();
            return new TruckDirector().constructTruck(builder, id, type, model,
                    enginePower, maxSpeed, productionDate, price);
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

    private DataFormat askFormat() {
        System.out.println("Выберите формат:");
        DataFormat[] formats = DataFormat.values();
        for (int i = 0; i < formats.length; i++) {
            System.out.println((i + 1) + ". " + formats[i].getTitle()
                    + " (" + formats[i].getDefaultFileName() + ")");
        }
        System.out.print("Выбор: ");
        DataFormat format = DataFormat.fromChoice(scanner.nextLine());
        if (format == null) {
            System.out.println("Неверный выбор");
        }
        return format;
    }

    private void saveData() throws Exception {
        DataFormat format = askFormat();
        if (format == null)
            return;
        String file = askFileName("Имя файла", format.getDefaultFileName());
        DataFileManager.getInstance().saveTrucks(listStorage.getAll(), file, format);
        System.out.println("Сохранено в " + file);
    }

    private void loadData() throws Exception {
        DataFormat format = askFormat();
        if (format == null)
            return;
        String file = askFileName("Имя файла", format.getDefaultFileName());
        List<Truck> loaded = DataFileManager.getInstance().loadTrucks(file, format);
        reloadStorages(loaded);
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

    private void archiveData() throws Exception {
        String file = askFileName("Имя файла для TXT", TXT_FILE);
        String zip = askFileName("Имя архива", ZIP_FILE);
        DataFileManager.getInstance().archive(listStorage.getAll(), file, zip);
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