package com.factory.io;

import com.factory.model.Truck;
import com.factory.util.ParallelExecutor;
import com.google.gson.*;

import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class JsonFileHandler {
    private static final ThreadLocal<SimpleDateFormat> SDF =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("dd.MM.yyyy"));

    private static Gson createGson() {
        return new GsonBuilder()
                .registerTypeAdapter(Date.class,
                        (JsonSerializer<Date>) (src, type,
                                ctx) -> new JsonPrimitive(src == null ? "" : SDF.get().format(src)))
                .registerTypeAdapter(Date.class, (JsonDeserializer<Date>) (json, type, ctx) -> {
                    try {
                        String s = json.getAsString();
                        return (s == null || s.isEmpty()) ? null : SDF.get().parse(s);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .setPrettyPrinting()
                .create();
    }

    public static void writeToJson(String fileName, List<Truck> trucks) throws IOException {
        try (Writer w = Files.newBufferedWriter(Path.of(fileName), StandardCharsets.UTF_8)) {
            createGson().toJson(trucks, w);
        }
    }

    public static List<Truck> readFromJson(String fileName) throws IOException {
        File f = new File(fileName);
        if (!f.exists())
            return new ArrayList<>();
        String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
        return fromJsonString(content);
    }

    public static String toJsonString(List<Truck> trucks) {
        return createGson().toJson(trucks);
    }

    public static List<Truck> fromJsonString(String json) {
        if (json == null || json.isBlank())
            return new ArrayList<>();
        JsonElement root;
        try {
            root = JsonParser.parseString(json);
        } catch (Exception e) {
            System.err.println("Ошибка разбора JSON: " + e.getMessage());
            return new ArrayList<>();
        }
        if (root == null || !root.isJsonArray())
            return new ArrayList<>();

        List<JsonElement> elements = new ArrayList<>();
        for (JsonElement element : root.getAsJsonArray()) {
            elements.add(element);
        }

        Gson gson = createGson();
        List<Truck> results = ParallelExecutor.map(elements, element -> {
            try {
                return gson.fromJson(element, Truck.class);
            } catch (Exception e) {
                System.err.println("Ошибка JSON-элемента: " + e.getMessage());
                return null;
            }
        });
        results.removeIf(Objects::isNull);
        return results;
    }
}
