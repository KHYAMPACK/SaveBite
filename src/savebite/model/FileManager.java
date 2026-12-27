package savebite.model;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Saves and loads an object from a file.
 *
 * @param <T> type of the saved object
 */
@Developer(name = "Mert", studentId = "22503239")
public class FileManager<T extends Serializable> {

    /**
     * Writes the object to the file.
     *
     * @param data the object to save
     * @param fileName name of the file
     * @throws SaveBiteException if the file cant be written
     */
    public void save(T data, String fileName) throws SaveBiteException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileName))) {
            out.writeObject(data);
        } catch (IOException e) {
            throw new SaveBiteException("could not save", e);
        }
    }

    /**
     * Reads the object from the file.
     *
     * @param fileName name of the file
     * @return the object
     * @throws SaveBiteException if the file cant be read
     */
    @SuppressWarnings("unchecked")
    public T load(String fileName) throws SaveBiteException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fileName))) {
            return (T) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new SaveBiteException("could not read the data file", e);
        }
    }
}
