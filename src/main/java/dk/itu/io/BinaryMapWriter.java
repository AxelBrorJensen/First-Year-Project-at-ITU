package dk.itu.io;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

public class BinaryMapWriter {
    public void write(String filepath, LoadedMapData data) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(filepath), 1024 * 1024))) {
            out.writeObject(data);
        }
    }
}
