package com.factory.io;

import com.factory.model.Truck;
import com.factory.util.ParallelExecutor;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class XmlStaxFileHandler {
    private static final ThreadLocal<SimpleDateFormat> SDF =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("dd.MM.yyyy"));

    private record RawTruck(int index, String id, Map<String, String> fields) {
    }

    public static void writeToXmlStax(String fileName, List<Truck> trucks) throws Exception {
        XMLOutputFactory factory = XMLOutputFactory.newInstance();
        try (OutputStream out = Files.newOutputStream(Path.of(fileName))) {
            XMLStreamWriter writer = factory.createXMLStreamWriter(out, "UTF-8");
            try {
                writer.writeStartDocument("UTF-8", "1.0");
                writer.writeCharacters("\n");
                writer.writeStartElement("trucks");
                writer.writeCharacters("\n");

                for (Truck t : trucks) {
                    writer.writeCharacters("  ");
                    writer.writeStartElement("truck");
                    writer.writeAttribute("id", String.valueOf(t.getId()));
                    writer.writeCharacters("\n");

                    writeElement(writer, "type", t.getType());
                    writeElement(writer, "model", t.getModel());
                    writeElement(writer, "enginePower", String.valueOf(t.getEnginePower()));
                    writeElement(writer, "maxSpeed", String.valueOf(t.getMaxSpeed()));
                    writeElement(writer, "productionDate",
                            t.getProductionDate() != null ? SDF.get().format(t.getProductionDate()) : "");
                    writeElement(writer, "price", String.valueOf(t.getPrice()));

                    writer.writeCharacters("  ");
                    writer.writeEndElement();
                    writer.writeCharacters("\n");
                }

                writer.writeEndElement();
                writer.writeCharacters("\n");
                writer.writeEndDocument();
                writer.flush();
            } finally {
                writer.close();
            }
        }
    }

    private static void writeElement(XMLStreamWriter writer, String name, String value)
            throws XMLStreamException {
        writer.writeCharacters("    ");
        writer.writeStartElement(name);
        writer.writeCharacters(value == null ? "" : value);
        writer.writeEndElement();
        writer.writeCharacters("\n");
    }

    public static List<Truck> readFromXmlStax(String fileName) throws Exception {
        File file = new File(fileName);
        if (!file.exists())
            return new ArrayList<>();

        XMLInputFactory factory = XMLInputFactory.newInstance();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);

        List<RawTruck> rawTrucks = new ArrayList<>();
        try (InputStream in = Files.newInputStream(file.toPath())) {
            XMLStreamReader reader = factory.createXMLStreamReader(in, "UTF-8");
            try {
                String currentId = null;
                Map<String, String> currentFields = null;
                String currentTag = null;
                StringBuilder text = new StringBuilder();
                int index = 0;

                while (reader.hasNext()) {
                    int event = reader.next();
                    if (event == XMLStreamConstants.START_ELEMENT) {
                        String name = reader.getLocalName();
                        if ("truck".equals(name)) {
                            currentId = reader.getAttributeValue(null, "id");
                            currentFields = new HashMap<>();
                            currentTag = null;
                            text.setLength(0);
                        } else if (currentFields != null) {
                            currentTag = name;
                            text.setLength(0);
                        }
                    } else if (event == XMLStreamConstants.CHARACTERS
                            || event == XMLStreamConstants.CDATA) {
                        if (currentFields != null && currentTag != null) {
                            text.append(reader.getText());
                        }
                    } else if (event == XMLStreamConstants.END_ELEMENT) {
                        String name = reader.getLocalName();
                        if ("truck".equals(name)) {
                            if (currentFields != null && currentId != null) {
                                rawTrucks.add(new RawTruck(index, currentId, currentFields));
                            }
                            index++;
                            currentId = null;
                            currentFields = null;
                            currentTag = null;
                        } else if (currentFields != null && currentTag != null) {
                            currentFields.put(currentTag, text.toString());
                            currentTag = null;
                        }
                    }
                }
            } finally {
                reader.close();
            }
        }

        List<Truck> results = ParallelExecutor.map(rawTrucks, raw -> {
            try {
                return XmlTruckParser.parse(raw.id(), raw.fields());
            } catch (Exception e) {
                System.err.println("Ошибка XML-элемента #" + raw.index() + ": " + e.getMessage());
                return null;
            }
        });
        results.removeIf(Objects::isNull);
        return results;
    }
}
