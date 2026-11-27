package com.factory;

import com.factory.builder.ConcreteTruckBuilder;
import com.factory.builder.TruckDirector;
import com.factory.io.DataFileManager;
import com.factory.io.DataFileManager.DataFormat;
import com.factory.model.Truck;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataFileManagerTest {
    private static final String FILE = "test_singleton_trucks.txt";

    @AfterEach
    void clean() {
        DataFileManager.getInstance().connect(DataFileManager.DEFAULT_FILE);
        new File(FILE).delete();
        for (DataFormat format : DataFormat.values()) {
            new File("test_singleton_" + format.name().toLowerCase() + ".dat").delete();
        }
        new File("test_singleton_xml_dom.xml").delete();
        new File("test_singleton_xml_stax.xml").delete();
    }

    @Test
    void returnsSameInstance() {
        DataFileManager first = DataFileManager.getInstance();
        DataFileManager second = DataFileManager.getInstance();
        assertSame(first, second);
    }

    @Test
    void connectsAndRoundTripsThroughSingleton() throws Exception {
        DataFileManager manager = DataFileManager.getInstance();
        manager.connect(FILE);
        assertTrue(manager.getDataFile().exists());

        Truck truck = sampleTruck();
        manager.saveTrucks(List.of(truck));

        List<Truck> loaded = manager.loadTrucks();
        assertEquals(1, loaded.size());
        assertEquals("FH16", loaded.get(0).getModel());
    }

    @Test
    void roundTripsAllFormatsThroughSingleton() throws Exception {
        DataFileManager manager = DataFileManager.getInstance();
        Truck truck = sampleTruck();
        for (DataFormat format : DataFormat.values()) {
            String file = "test_singleton_" + format.name().toLowerCase() + ".dat";
            if (format == DataFormat.XML_DOM)
                file = "test_singleton_xml_dom.xml";
            else if (format == DataFormat.XML_STAX)
                file = "test_singleton_xml_stax.xml";

            manager.saveTrucks(List.of(truck), file, format);
            List<Truck> loaded = manager.loadTrucks(file, format);
            assertEquals(1, loaded.size(), "Формат " + format);
            assertEquals("Volvo", loaded.get(0).getType(), "Формат " + format);
            assertEquals(750, loaded.get(0).getEnginePower(), 0.001, "Формат " + format);
        }
    }

    @Test
    void formatChoiceParsesNumbers() {
        assertEquals(DataFormat.TXT, DataFormat.fromChoice("1"));
        assertEquals(DataFormat.JSON, DataFormat.fromChoice("4"));
        assertNull(DataFormat.fromChoice("99"));
        assertNull(DataFormat.fromChoice("abc"));
    }

    private Truck sampleTruck() throws Exception {
        return new TruckDirector().constructTruck(new ConcreteTruckBuilder(),
                1, "Volvo", "FH16", 750, 120,
                new SimpleDateFormat("dd.MM.yyyy").parse("15.03.2020"), 100000);
    }
}
