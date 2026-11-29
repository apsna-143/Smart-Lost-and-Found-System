
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;

public class FileHandler {

    private static final String DATA_FOLDER = "data";

    private static final String LOST_FILE =
            DATA_FOLDER + "/lost_items.csv";

    private static final String FOUND_FILE =
            DATA_FOLDER + "/found_items.csv";

    // Create data folder if it does not exist
    private static void createFolder() throws IOException {
        Files.createDirectories(Paths.get(DATA_FOLDER));
    }

    // Remove commas and newlines to protect CSV format
    private static String clean(String value) {
        if (value == null) return "";
        return value.replace(",", " ")
                    .replace("\n", " ")
                    .replace("\r", " ");
    }

    // Save all lost items
    public static void saveLostItems(
            ArrayList<LostItem> items) throws IOException {

        createFolder();

        try (BufferedWriter writer =
                Files.newBufferedWriter(Paths.get(LOST_FILE))) {

            for (LostItem item : items) {

                String line =
                        clean(item.getId()) + "," +
                        clean(item.getItemName()) + "," +
                        clean(item.getCategory()) + "," +
                        clean(item.getDescription()) + "," +
                        clean(item.getLocation()) + "," +
                        clean(item.getDate()) + "," +
                        clean(item.getContact());

                writer.write(line);
                writer.newLine();
            }
        }
    }

    // Load all lost items
    public static ArrayList<LostItem> loadLostItems()
            throws IOException {

        ArrayList<LostItem> items = new ArrayList<>();

        createFolder();

        Path path = Paths.get(LOST_FILE);

        if (!Files.exists(path)) {
            return items;
        }

        try (BufferedReader reader =
                Files.newBufferedReader(path)) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length == 7) {

                    items.add(new LostItem(
                            data[0], data[1], data[2],
                            data[3], data[4], data[5],
                            data[6]
                    ));
                }
            }
        }

        return items;
    }

    // Save all found items
    public static void saveFoundItems(
            ArrayList<FoundItem> items) throws IOException {

        createFolder();

        try (BufferedWriter writer =
                Files.newBufferedWriter(Paths.get(FOUND_FILE))) {

            for (FoundItem item : items) {

                String line =
                        clean(item.getId()) + "," +
                        clean(item.getItemName()) + "," +
                        clean(item.getCategory()) + "," +
                        clean(item.getDescription()) + "," +
                        clean(item.getLocation()) + "," +
                        clean(item.getDate()) + "," +
                        clean(item.getContact());

                writer.write(line);
                writer.newLine();
            }
        }
    }

    // Load all found items
    public static ArrayList<FoundItem> loadFoundItems()
            throws IOException {

        ArrayList<FoundItem> items = new ArrayList<>();

        createFolder();

        Path path = Paths.get(FOUND_FILE);

        if (!Files.exists(path)) {
            return items;
        }

        try (BufferedReader reader =
                Files.newBufferedReader(path)) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length == 7) {

                    items.add(new FoundItem(
                            data[0], data[1], data[2],
                            data[3], data[4], data[5],
                            data[6]
                    ));
                }
            }
        }

        return items;
    }
}
