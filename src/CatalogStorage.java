import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class CatalogStorage {

    public static void saveCatalog(Catalog<MediaItem> catalog, String filename) {
        try (ObjectOutputStream output =
                     new ObjectOutputStream(new FileOutputStream(filename))) {
            output.writeObject(catalog);
            System.out.println("Catalog saved successfully to " + filename);
        } catch (IOException e) {
            System.out.println("Failed to save catalog: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static Catalog<MediaItem> loadCatalog(String filename) {
        try (ObjectInputStream input =
                     new ObjectInputStream(new FileInputStream(filename))) {
            return (Catalog<MediaItem>) input.readObject();
        } catch (FileNotFoundException e) {
            System.out.println("No existing snapshot found at " + filename + ". Starting fresh catalog.");
            return new Catalog<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Failed to load catalog: " + e.getMessage());
            return new Catalog<>();
        }
    }
}