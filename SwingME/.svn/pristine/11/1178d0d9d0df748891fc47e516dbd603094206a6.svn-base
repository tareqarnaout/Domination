package net.yura.io;

import net.yura.mobile.io.kxml2.KXmlSerializer;
import java.io.IOException;
import java.io.StringWriter;

public class XMLUtils {

    public static String escapeXml(String text) {
        try {
            KXmlSerializer serializer = new KXmlSerializer();
            StringWriter writer = new StringWriter();
            serializer.setOutput(writer);
            serializer.text(text);
            return writer.toString();
        }
        catch(IOException ex) {
            throw new IllegalArgumentException("bad text: " + text, ex);
        }
    }
}
