package com.factory.io;

import com.factory.model.Truck;
import com.factory.util.Encryptor;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class EncFileHandler {
    private static final String KEY = "truck-factory-secret-key";

    public static void writeToEnc(String fileName, List<Truck> trucks) throws Exception {
        String json = JsonFileHandler.toJsonString(trucks);
        String encrypted = Encryptor.encrypt(json, KEY);
        Files.writeString(Path.of(fileName), encrypted, StandardCharsets.UTF_8);
    }

    public static List<Truck> readFromEnc(String fileName) throws Exception {
        File file = new File(fileName);
        if (!file.exists())
            return new ArrayList<>();
        String encrypted = Files.readString(file.toPath(), StandardCharsets.UTF_8);
        String json = Encryptor.decrypt(encrypted, KEY);
        return JsonFileHandler.fromJsonString(json);
    }
}
