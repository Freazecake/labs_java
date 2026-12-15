package com.factory;

import com.factory.builder.ConcreteTruckBuilder;
import com.factory.builder.TruckDirector;
import com.factory.gui.FileTaskService;
import com.factory.io.DataFileManager.DataFormat;
import com.factory.model.Truck;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class FileTaskServiceTest {
    private static final String JSON_FILE = "test_async.json";
    private static final String XML_FILE = "test_async.xml";

    @AfterEach
    void clean() {
        new File(JSON_FILE).delete();
        new File(XML_FILE).delete();
    }

    @Test
    void asyncSaveAndLoadJsonAndXml() throws Exception {
        Truck first = new TruckDirector().constructTruck(new ConcreteTruckBuilder(),
                1, "Volvo", "FH16", 750, 120,
                new SimpleDateFormat("dd.MM.yyyy").parse("15.03.2020"), 100000);
        Truck second = new TruckDirector().constructTruck(new ConcreteTruckBuilder(),
                2, "Scania", "R500", 500, 110,
                new SimpleDateFormat("dd.MM.yyyy").parse("10.01.2021"), 115000);
        List<Truck> trucks = List.of(first, second);

        try (FileTaskService service = new FileTaskService()) {
            service.saveAsync(JSON_FILE, DataFormat.JSON, trucks).get(5, TimeUnit.SECONDS);
            service.saveAsync(XML_FILE, DataFormat.XML_DOM, trucks).get(5, TimeUnit.SECONDS);
            assertTrue(new File(JSON_FILE).exists());
            assertTrue(new File(XML_FILE).exists());

            List<Truck> loadedJson = service
                    .loadAsync(JSON_FILE, DataFormat.JSON)
                    .get(5, TimeUnit.SECONDS);
            List<Truck> loadedXml = service
                    .loadAsync(XML_FILE, DataFormat.XML_DOM)
                    .get(5, TimeUnit.SECONDS);
            assertEquals(2, loadedJson.size());
            assertEquals(2, loadedXml.size());
            assertEquals("FH16", loadedJson.get(0).getModel());
            assertEquals("R500", loadedXml.get(1).getModel());
        }
    }
}
