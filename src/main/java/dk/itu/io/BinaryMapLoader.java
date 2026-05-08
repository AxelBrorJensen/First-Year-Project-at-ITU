package dk.itu.io;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

public class BinaryMapLoader implements MapDataLoader {
    private final String filepath;

    public BinaryMapLoader(String filepath) {
        this.filepath = filepath;
    }

    @Override
    public LoadedMapData load() {
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(filepath), 1024 * 1024))) {
            return (LoadedMapData) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load serialized map from " + filepath, e);
        }
    }
}
