package dk.itu.Interfaces_Abstract;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public abstract class FileParser {

    public String getAttribute(String s, String key) {
        String pattern = key + "=\"";
        int start = s.indexOf(pattern);
        if (start == -1) {
            return null;
        }
        int valueStart = start + pattern.length();
        int valueEnd = s.indexOf('"', valueStart);
        return s.substring(valueStart, valueEnd);
    }

    public double getAttributeDouble(String s, String key) {
        String val = getAttribute(s, key);
        if (val == null) {
            return Double.NaN;
        }
        return Double.parseDouble(val);
    }

    public long getAttributeLong(String s, String key) {
        String val = getAttribute(s, key);
        if (val == null) {
            return 0L;
        }
        return Long.parseLong(val);
    }

    public static BufferedReader getBufferedReader(Class<?> clazz, String fileName) throws IOException {
        InputStream is = clazz.getResourceAsStream("/data/" + fileName);

        if (is == null) {
            throw new IOException("File not found in resources: /data/" + fileName);
        }

        if (fileName.endsWith(".zip")) {
            ZipInputStream zis = new ZipInputStream(is);

            String expectedExtension = null;

            if (fileName.contains(".osm")) {
                expectedExtension = ".osm";
            } else if (fileName.contains(".hc")) {
                expectedExtension = ".hc";
            }

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if (!entry.isDirectory()) {

                    if (expectedExtension == null || entry.getName().endsWith(expectedExtension)) {
                        return new BufferedReader(
                                new InputStreamReader(zis, StandardCharsets.UTF_8)
                        );
                    }
                }
            }

            throw new IOException("No matching file found inside zip: " + fileName);
        }

        return new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
    }
}
