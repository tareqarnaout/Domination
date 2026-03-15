package net.yura.io;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.yura.mobile.io.json.JSONTokener;
import net.yura.mobile.io.json.JSONWriter;

// use maps, to allow for null values
public class JSONUtil extends net.yura.mobile.io.JSONUtil {

    public JSONUtil() {
        useListForArray = true;
    }

    public Object load(String text) {
        try {
            return load(new StringReader(text));
        }
        catch (IOException ex) {
            throw new IllegalArgumentException("bad json " + text);
        }
    }

    public String save(Object obj) {
        StringWriter writer = new StringWriter();
        try {
            save(writer, obj);
        }
        catch (IOException ex) {
            throw new IllegalArgumentException("bad object " + obj);
        }
        return writer.toString();
    }

    protected Object readObject(JSONTokener x) throws IOException {
        char c = x.nextClean();
        x.back();
        if (c == '{') {
            x.startObject();
            if (x.nextClean() == '}') {
                return Collections.emptyMap();
            } else {
                x.back();
                Map<String, Object> map = new HashMap(); // we HAVE to use HashMap, as Hashtable does not allow null values
                for (boolean end = false; !end; end = x.endObject()) {
                    String key = x.nextKey();
                    Object obj = this.readObject(x);
                    map.put(key, obj);
                }
                return map;
            }
        }
        return super.readObject(x);
    }

    @Override
    protected void saveObject(JSONWriter serializer, Object object) throws IOException {
        if (object instanceof List && !(object instanceof java.util.Vector)) {
            List list = (List) object;
            serializer.array();
            for (Object obj : list) {
                saveObject(serializer, obj);
            }
            serializer.endArray();
        }
        else if (object instanceof Map && !(object instanceof java.util.Hashtable)) {
            Map<String, Object> map = (Map<String, Object>) object;
            serializer.object();
            for (String key : map.keySet()) {
                Object value = map.get(key);
                serializer.key(key);
                saveObject(serializer, value);
            }
            serializer.endObject();
        }
        else {
            super.saveObject(serializer, object);
        }
    }
}
