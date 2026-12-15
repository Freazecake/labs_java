package com.factory.io;

import com.factory.model.Truck;
import com.factory.util.Archiver;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Singleton для первоначального подключения и доступа к файлу данных.
 */
public final class DataFileManager {
    public static final String DEFAULT_FILE = "trucks.txt";

    /**
     * Форматы хранения данных, поддерживаемые менеджером.
     */
    public enum DataFormat {
        TXT("TXT", "trucks.txt"),
        XML_DOM("XML (DOM)", "trucks.xml"),
        XML_STAX("XML (StAX)", "trucks.xml"),
        JSON("JSON", "trucks.json"),
        ENC("ENC (зашифрованный)", "trucks.enc");

        private final String title;
        private final String defaultFileName;

        DataFormat(String title, String defaultFileName) {
            this.title = title;
            this.defaultFileName = defaultFileName;
        }

        public String getTitle() {
            return title;
        }

        public String getDefaultFileName() {
            return defaultFileName;
        }

        public static DataFormat fromChoice(String choice) {
            try {
                int index = Integer.parseInt(choice.trim()) - 1;
                DataFormat[] formats = values();
                if (index >= 0 && index < formats.length) {
                    return formats[index];
                }
            } catch (Exception ignored) {
            }
            return null;
        }
    }

    private static volatile DataFileManager instance;

    private volatile File dataFile;

    private DataFileManager(String fileName) {
        connect(fileName);
    }

    public static DataFileManager getInstance() {
        if (instance == null) {
            synchronized (DataFileManager.class) {
                if (instance == null) {
                    instance = new DataFileManager(DEFAULT_FILE);
                }
            }
        }
        return instance;
    }

    public synchronized void connect(String fileName) {
        this.dataFile = new File(fileName);
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            File parent = dataFile.getAbsoluteFile().getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (!dataFile.exists()) {
                dataFile.createNewFile();
            }
        } catch (IOException e) {
            System.err.println("Не удалось подключиться к файлу данных: " + dataFile + " (" + e.getMessage() + ")");
        }
    }

    public synchronized File getDataFile() {
        return dataFile;
    }

    public void saveTrucks(List<Truck> trucks, String fileName, DataFormat format)
            throws Exception {
        connect(fileName);
        switch (format) {
            case TXT:
                TxtFileHandler.writeToFile(fileName, trucks);
                break;
            case XML_DOM:
                XmlFileHandler.writeToXml(fileName, trucks);
                break;
            case XML_STAX:
                XmlStaxFileHandler.writeToXmlStax(fileName, trucks);
                break;
            case JSON:
                JsonFileHandler.writeToJson(fileName, trucks);
                break;
            case ENC:
                EncFileHandler.writeToEnc(fileName, trucks);
                break;
            default:
                throw new IllegalArgumentException("Неизвестный формат: " + format);
        }
    }

    public List<Truck> loadTrucks(String fileName, DataFormat format)
            throws Exception {
        connect(fileName);
        switch (format) {
            case TXT:
                return TxtFileHandler.readFromFile(fileName);
            case XML_DOM:
                return XmlFileHandler.readFromXml(fileName);
            case XML_STAX:
                return XmlStaxFileHandler.readFromXmlStax(fileName);
            case JSON:
                return JsonFileHandler.readFromJson(fileName);
            case ENC:
                return EncFileHandler.readFromEnc(fileName);
            default:
                throw new IllegalArgumentException("Неизвестный формат: " + format);
        }
    }

    public List<Truck> loadTrucks() {
        File current = dataFile;
        try {
            return loadTrucks(current.getPath(), DataFormat.TXT);
        } catch (Exception e) {
            throw new IllegalStateException("Ошибка загрузки данных: " + e.getMessage(), e);
        }
    }

    public void saveTrucks(List<Truck> trucks) {
        File current = dataFile;
        try {
            saveTrucks(trucks, current.getPath(), DataFormat.TXT);
        } catch (Exception e) {
            throw new IllegalStateException("Ошибка сохранения данных: " + e.getMessage(), e);
        }
    }

    public synchronized void archive(List<Truck> trucks, String txtFileName, String zipFileName)
            throws Exception {
        saveTrucks(trucks, txtFileName, DataFormat.TXT);
        Archiver.zipFile(txtFileName, zipFileName);
    }
}
