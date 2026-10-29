package com.factory;

import com.factory.io.EncFileHandler;
import com.factory.io.JsonFileHandler;
import com.factory.io.XmlFileHandler;
import com.factory.io.XmlStaxFileHandler;
import com.factory.model.Truck;
import org.junit.jupiter.api.*;

import java.io.File;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JsonXmlTest {
    private static final String XML = "test_trucks.xml";
    private static final String JSON = "test_trucks.json";
    private static final String ENC = "test_trucks.enc";

    @AfterEach
    void clean() {
        new File(XML).delete();
        new File(JSON).delete();
        new File(ENC).delete();
    }

    private Truck make() {
        Truck t = new Truck();
        t.setId(10);
        t.setType("MAN");
        t.setModel("TGX");
        t.setEnginePower(540);
        t.setMaxSpeed(100);
        t.setProductionDate(new Date(1571000000000L));
        t.setPrice(98000);
        return t;
    }

    @Test
    void xmlRoundTrip() throws Exception {
        XmlFileHandler.writeToXml(XML, List.of(make()));
        List<Truck> loaded = XmlFileHandler.readFromXml(XML);
        assertEquals(1, loaded.size());
        assertEquals("MAN", loaded.get(0).getType());
    }

    @Test
    void xmlStaxRoundTrip() throws Exception {
        XmlStaxFileHandler.writeToXmlStax(XML, List.of(make()));
        List<Truck> loaded = XmlStaxFileHandler.readFromXmlStax(XML);
        assertEquals(1, loaded.size());
        assertEquals("TGX", loaded.get(0).getModel());
        assertNotNull(loaded.get(0).getProductionDate());
    }

    @Test
    void xmlStaxReadsDomFile() throws Exception {
        XmlFileHandler.writeToXml(XML, List.of(make()));
        List<Truck> loaded = XmlStaxFileHandler.readFromXmlStax(XML);
        assertEquals(1, loaded.size());
        assertEquals("MAN", loaded.get(0).getType());
    }

    @Test
    void xmlDomReadsStaxFile() throws Exception {
        XmlStaxFileHandler.writeToXmlStax(XML, List.of(make()));
        List<Truck> loaded = XmlFileHandler.readFromXml(XML);
        assertEquals(1, loaded.size());
        assertEquals(10, loaded.get(0).getId());
    }

    @Test
    void encRoundTrip() throws Exception {
        EncFileHandler.writeToEnc(ENC, List.of(make()));
        List<Truck> loaded = EncFileHandler.readFromEnc(ENC);
        assertEquals(1, loaded.size());
        assertEquals("MAN", loaded.get(0).getType());
        assertNotNull(loaded.get(0).getProductionDate());
    }

    @Test
    void jsonRoundTrip() throws Exception {
        JsonFileHandler.writeToJson(JSON, List.of(make()));
        List<Truck> loaded = JsonFileHandler.readFromJson(JSON);
        assertEquals(1, loaded.size());
        assertEquals("TGX", loaded.get(0).getModel());
        assertNotNull(loaded.get(0).getProductionDate());
    }
}