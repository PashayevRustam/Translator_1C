package az.translator.parser;

import az.translator.extractor.MetadataExtractor;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

public class XmlProcessor {

    private static final Set<String> TRANSLATABLE = Set.of(
            "synonym",
            "toolTip",
            "objectPresentation",
            "extendedPresentation",
            "listPresentation",
            "title",
            "explanation"
    );

    public static void process(Path path) throws Exception {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);

        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(path.toFile());

        walk(path, doc.getDocumentElement());

    }

    public static void importTranslations(
            Path path,
            Map<String, String> translations)
            throws Exception {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);

        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(path.toFile());

        applyTranslations(
                document.getDocumentElement(),
                translations
        );

        saveDocument(document, path);
    }

    private static void walk(Path path, Node node) {

        if (node.getNodeType() != Node.ELEMENT_NODE)
            return;

        String nodeName = node.getLocalName();

        if (nodeName == null)
            nodeName = node.getNodeName();

        if (TRANSLATABLE.contains(nodeName)) {

            processTranslation(path, (Element) node);

        }

        NodeList children = node.getChildNodes();

        for (int i = 0; i < children.getLength(); i++) {

            walk(path, children.item(i));

        }

    }

    private static void applyTranslations(
            Element root,
            Map<String, String> translations) {

        for (String tag : TRANSLATABLE) {

            NodeList nodes = root.getElementsByTagName(tag);

            for (int i = 0; i < nodes.getLength(); i++) {

                updateTranslation(
                        (Element) nodes.item(i),
                        translations
                );

            }

        }

    }

    private static void updateTranslation(
            Element translationNode,
            Map<String, String> translations) {

        Element keyElement =
                getFirstChild(translationNode, "key");

        Element valueElement =
                getFirstChild(translationNode, "value");

        if (keyElement == null || valueElement == null) {
            return;
        }

        if (!"ru".equals(keyElement.getTextContent())) {
            return;
        }

        String source = valueElement.getTextContent();

        String translated = translations.get(source);

        if (translated == null || translated.isBlank()) {
            return;
        }

        Element azSynonym = findNextTranslation(translationNode);

        if (azSynonym != null) {

            Element azValue =
                    getFirstChild(azSynonym, "value");

            if (azValue != null) {
                azValue.setTextContent(translated);
            }

        } else {

            createAzTranslation(
                    translationNode,
                    translated
            );

        }

    }

    private static Element findNextTranslation(
            Element translationNode) {

        Node node = nextElement(translationNode);

        while (node != null) {

            Element element = (Element) node;

            if (!translationNode.getTagName()
                    .equals(element.getTagName())) {

                break;

            }

            Element key =
                    getFirstChild(element, "key");

            if (key != null &&
                    "az".equals(key.getTextContent())) {

                return element;

            }

            if (key != null &&
                    "ru".equals(key.getTextContent())) {

                break;

            }

            node = nextElement(node);

        }

        return null;

    }

    private static void createAzTranslation(
            Element translationNode,
            String translated) {

        Document document = translationNode.getOwnerDocument();

        Element translation =
                document.createElement(
                        translationNode.getTagName()
                );

        Element key = document.createElement("key");
        key.setTextContent("az");

        Element value = document.createElement("value");
        value.setTextContent(translated);

        translation.appendChild(key);
        translation.appendChild(value);

        Node parent = translationNode.getParentNode();

        Node next = nextElement(translationNode);

        if (next != null) {

            parent.insertBefore(
                    translation,
                    next
            );

        } else {

            parent.appendChild(
                    translation
            );

        }

    }

    private static Node nextElement(Node node) {

        Node next = node.getNextSibling();

        while (next != null &&
                next.getNodeType() != Node.ELEMENT_NODE) {

            next = next.getNextSibling();

        }

        return next;

    }

    private static Element getFirstChild(
            Element parent,
            String name) {

        NodeList list =
                parent.getElementsByTagName(name);

        if (list.getLength() == 0) {
            return null;
        }

        return (Element) list.item(0);

    }

    private static void processTranslation(Path path, Element element) {

        String key = "";
        String value = "";

        NodeList children = element.getChildNodes();

        for (int i = 0; i < children.getLength(); i++) {

            Node child = children.item(i);

            if (child.getNodeType() != Node.ELEMENT_NODE)
                continue;

            String childName = child.getLocalName();

            if (childName == null)
                childName = child.getNodeName();

            switch (childName) {

                case "key" -> key = child.getTextContent().trim();

                case "value" -> value = child.getTextContent().trim();

            }

        }

        MetadataExtractor.add(
                path.toString(),
                element.getNodeName(),
                key,
                value
        );

    }

    private static void saveDocument(
            Document document,
            Path path)
            throws Exception {

        TransformerFactory factory = TransformerFactory.newInstance();

        Transformer transformer = factory.newTransformer();

        transformer.setOutputProperty(
                OutputKeys.INDENT,
                "yes"
        );

        transformer.setOutputProperty(
                OutputKeys.ENCODING,
                "UTF-8"
        );

        transformer.setOutputProperty(
                "{http://xml.apache.org/xslt}indent-amount",
                "4"
        );

        transformer.setOutputProperty(
                OutputKeys.STANDALONE,
                "no"
        );

        transformer.transform(
                new DOMSource(document),
                new StreamResult(path.toFile())
        );

    }

}