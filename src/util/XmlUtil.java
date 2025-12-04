package util;

import model.Book;
import model.Resource;
import model.Tool;
import model.Record;
import model.MusicalInstrument;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Утилітний клас для експорту/імпорту каталогу в XML.
 */
public class XmlUtil {

    public static void exportCatalog(List<Resource> resources, String filename) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("library_catalog");
            doc.appendChild(root);

            for (Resource r : resources) {
                Element item;
                if (r instanceof Book) {
                    item = doc.createElement("book");
                    item.setAttribute("author", ((Book) r).getAuthor());
                    item.setAttribute("isbn", ((Book) r).getIsbn());
                } else if (r instanceof Tool) {
                    item = doc.createElement("tool");
                    // Припускаємо, що ви додали геттери в Tool.java
                    item.setAttribute("brand", ((Tool) r).getBrand());
                    item.setAttribute("condition", ((Tool) r).getCondition());
                } else if (r instanceof Record) {
                    item = doc.createElement("record");
                    item.setAttribute("artist", ((Record) r).getArtist());
                    item.setAttribute("genre", ((Record) r).getGenre());
                    item.setAttribute("format", ((Record) r).getFormat());
                } else if (r instanceof MusicalInstrument) {
                    item = doc.createElement("instrument");
                    item.setAttribute("manufacturer", ((MusicalInstrument) r).getManufacturer());
                    item.setAttribute("type", ((MusicalInstrument) r).getInstrumentType());
                    item.setAttribute("serial", ((MusicalInstrument) r).getSerialNumber());
                } else {
                    continue;
                }



                // Спільні атрибути
                item.setAttribute("id", r.getId());
                item.setAttribute("price", String.valueOf(r.getBaseFee()));
                item.setAttribute("restricted", String.valueOf(r.isRestricted()));
                item.setTextContent(r.getTitle()); // Назва як текст всередині тегу

                root.appendChild(item);
            }

            // Збереження
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.transform(new DOMSource(doc), new StreamResult(new File(filename)));

            System.out.println("XML експорт завершено: " + filename);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Метод імпорту з XML можна додати аналогічно, якщо потрібно
    // Але для лаби часто вистачає лише експорту в XML для звітності.
}