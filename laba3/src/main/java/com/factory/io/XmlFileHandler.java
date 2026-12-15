package com.factory.io;

import com.factory.model.Truck;
import com.factory.util.ParallelExecutor;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class XmlFileHandler {
    private static final ThreadLocal<SimpleDateFormat> SDF =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("dd.MM.yyyy"));

    private record RawTruck(int index, String id, Map<String, String> fields) {
    }

    public static void writeToXml(String fileName, List<Truck> trucks) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.newDocument();

        Element root = doc.createElement("trucks");
        doc.appendChild(root);

        for (Truck t : trucks) {
            Element el = doc.createElement("truck");
            el.setAttribute("id", String.valueOf(t.getId()));
            append(doc, el, "type", t.getType());
            append(doc, el, "model", t.getModel());
            append(doc, el, "enginePower", String.valueOf(t.getEnginePower()));
            append(doc, el, "maxSpeed", String.valueOf(t.getMaxSpeed()));
            append(doc, el, "productionDate",
                    t.getProductionDate() != null ? SDF.get().format(t.getProductionDate()) : "");
            append(doc, el, "price", String.valueOf(t.getPrice()));
            root.appendChild(el);
        }

        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer tr = tf.newTransformer();
        tr.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        tr.setOutputProperty(OutputKeys.INDENT, "yes");
        tr.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        try (Writer w = Files.newBufferedWriter(Path.of(fileName), StandardCharsets.UTF_8)) {
            tr.transform(new DOMSource(doc), new StreamResult(w));
        }
    }

    private static void append(Document doc, Element parent, String name, String val) {
        Element e = doc.createElement(name);
        e.setTextContent(val == null ? "" : val);
        parent.appendChild(e);
    }

    public static List<Truck> readFromXml(String fileName) throws Exception {
        File file = new File(fileName);
        if (!file.exists())
            return new ArrayList<>();

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.parse(file);
        doc.getDocumentElement().normalize();

        NodeList list = doc.getElementsByTagName("truck");
        List<RawTruck> rawTrucks = new ArrayList<>();
        for (int i = 0; i < list.getLength(); i++) {
            Node node = list.item(i);
            if (node.getNodeType() != Node.ELEMENT_NODE)
                continue;
            Element el = (Element) node;
            Map<String, String> fields = new HashMap<>();
            fields.put("type", getText(el, "type"));
            fields.put("model", getText(el, "model"));
            fields.put("enginePower", getText(el, "enginePower"));
            fields.put("maxSpeed", getText(el, "maxSpeed"));
            fields.put("productionDate", getText(el, "productionDate"));
            fields.put("price", getText(el, "price"));
            rawTrucks.add(new RawTruck(i, el.getAttribute("id"), fields));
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

    private static String getText(Element el, String tag) {
        NodeList nl = el.getElementsByTagName(tag);
        return nl.getLength() == 0 ? "" : nl.item(0).getTextContent();
    }
}
