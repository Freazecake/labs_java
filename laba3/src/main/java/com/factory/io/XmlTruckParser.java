package com.factory.io;

import com.factory.model.Truck;

import java.text.SimpleDateFormat;
import java.util.Map;

/**
 * Преобразование извлечённых из XML полей в объект Truck.
 */
final class XmlTruckParser {
    private static final ThreadLocal<SimpleDateFormat> SDF =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("dd.MM.yyyy"));

    private XmlTruckParser() {
    }

    static Truck parse(String id, Map<String, String> fields) throws Exception {
        Truck t = new Truck();
        t.setId(Integer.parseInt(id.trim()));
        t.setType(value(fields, "type"));
        t.setModel(value(fields, "model"));
        t.setEnginePower(Double.parseDouble(value(fields, "enginePower")));
        t.setMaxSpeed(Integer.parseInt(value(fields, "maxSpeed")));
        String dateStr = value(fields, "productionDate");
        if (!dateStr.isEmpty()) {
            t.setProductionDate(SDF.get().parse(dateStr));
        }
        t.setPrice(Double.parseDouble(value(fields, "price")));
        return t;
    }

    private static String value(Map<String, String> fields, String key) {
        String val = fields.get(key);
        return val == null ? "" : val;
    }
}
