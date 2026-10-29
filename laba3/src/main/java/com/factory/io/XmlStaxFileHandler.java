package com.factory.io;

import com.factory.model.Truck;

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
import java.util.List;

public class XmlStaxFileHandler {
    private static final SimpleDateFormat SDF = new SimpleDateFormat("dd.MM.yyyy");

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
                            t.getProductionDate() != null ? SDF.format(t.getProductionDate()) : "");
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
        List<Truck> trucks = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists())
            return trucks;

        XMLInputFactory factory = XMLInputFactory.newInstance();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);

        try (InputStream in = Files.newInputStream(file.toPath())) {
            XMLStreamReader reader = factory.createXMLStreamReader(in, "UTF-8");
            try {
                Truck current = null;
                String currentTag = null;
                StringBuilder text = new StringBuilder();
                boolean valid = true;
                int index = 0;

                while (reader.hasNext()) {
                    int event = reader.next();
                    if (event == XMLStreamConstants.START_ELEMENT) {
                        String name = reader.getLocalName();
                        if ("truck".equals(name)) {
                            current = new Truck();
                            valid = true;
                            text.setLength(0);
                            String id = reader.getAttributeValue(null, "id");
                            try {
                                current.setId(Integer.parseInt(id));
                            } catch (Exception e) {
                                System.err.println("Ошибка XML-элемента #" + index
                                        + ": некорректный id");
                                valid = false;
                            }
                        } else if (current != null) {
                            currentTag = name;
                            text.setLength(0);
                        }
                    } else if (event == XMLStreamConstants.CHARACTERS
                            || event == XMLStreamConstants.CDATA) {
                        if (current != null && currentTag != null) {
                            text.append(reader.getText());
                        }
                    } else if (event == XMLStreamConstants.END_ELEMENT) {
                        String name = reader.getLocalName();
                        if ("truck".equals(name)) {
                            if (current != null && valid) {
                                trucks.add(current);
                            }
                            current = null;
                            currentTag = null;
                            index++;
                        } else if (current != null && currentTag != null) {
                            try {
                                applyField(current, currentTag, text.toString());
                            } catch (Exception e) {
                                System.err.println("Ошибка XML-элемента #" + index
                                        + ": " + e.getMessage());
                                valid = false;
                            }
                            currentTag = null;
                        }
                    }
                }
            } finally {
                reader.close();
            }
        }
        return trucks;
    }

    private static void applyField(Truck t, String tag, String value) throws Exception {
        if (value == null)
            value = "";
        switch (tag) {
            case "type":
                t.setType(value);
                break;
            case "model":
                t.setModel(value);
                break;
            case "enginePower":
                t.setEnginePower(Double.parseDouble(value));
                break;
            case "maxSpeed":
                t.setMaxSpeed(Integer.parseInt(value));
                break;
            case "productionDate":
                if (!value.isEmpty())
                    t.setProductionDate(SDF.parse(value));
                break;
            case "price":
                t.setPrice(Double.parseDouble(value));
                break;
            default:
                break;
        }
    }
}
