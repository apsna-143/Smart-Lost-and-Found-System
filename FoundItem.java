
public class FoundItem {

    private String id;
    private String itemName;
    private String category;
    private String description;
    private String location;
    private String date;
    private String contact;

    public FoundItem(String id, String itemName,
                     String category, String description,
                     String location, String date,
                     String contact) {

        this.id = id;
        this.itemName = itemName;
        this.category = category;
        this.description = description;
        this.location = location;
        this.date = date;
        this.contact = contact;
    }

    public String getId() {
        return id;
    }

    public String getItemName() {
        return itemName;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public String getDate() {
        return date;
    }

    public String getContact() {
        return contact;
    }
}
