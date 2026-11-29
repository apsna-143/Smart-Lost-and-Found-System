
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.UUID;

public class FoundItemForm {

    public static Parent createForm(Runnable onSaved) {

        // Main background
        VBox page = new VBox();
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: #F4F7FB;");

        // Form card
        VBox form = new VBox(13);
        form.setPadding(new Insets(30));
        form.setMaxWidth(700);
        form.setFillWidth(true);

        form.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: #E2E8F0;" +
            "-fx-border-radius: 14;"
        );

        // Heading
        Label heading = new Label("Report a Found Item");
        heading.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
            "Provide accurate details about the item you found on campus."
        );
        subtitle.setWrapText(true);
        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #64748B;"
        );

        Label sectionTitle = new Label("ITEM INFORMATION");
        sectionTitle.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #2563EB;"
        );

        // Item name
        TextField itemName = new TextField();
        itemName.setPromptText("Enter item name");
        styleField(itemName);

        // Category
        ComboBox<String> category = new ComboBox<>(
            FXCollections.observableArrayList(
                "Electronics",
                "Books",
                "Bags",
                "ID Cards",
                "Accessories",
                "Clothing",
                "Other"
            )
        );

        category.setPromptText("Select item category");
        category.setMaxWidth(Double.MAX_VALUE);
        styleField(category);

        // Description
        TextArea description = new TextArea();
        description.setPromptText(
            "Describe the item, including colour, brand and special marks..."
        );
        description.setPrefRowCount(4);
        description.setWrapText(true);
        description.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #CBD5E1;" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 13px;"
        );

        // Found location
        TextField location = new TextField();
        location.setPromptText(
            "Example: Library, CSE Block, Cafeteria"
        );
        styleField(location);

        // Date
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        styleField(datePicker);

        // Contact
        TextField contact = new TextField();
        contact.setPromptText("Enter 10-digit contact number");
        styleField(contact);

        Label contactHint = new Label(
            "Enter a valid 10-digit mobile number."
        );
        contactHint.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-text-fill: #94A3B8;"
        );

        // Status
        Label statusLabel = new Label();
        statusLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #15803D;"
        );

        // Submit button
        Button submitButton = new Button("Submit Found Item");
        submitButton.setPrefHeight(43);
        submitButton.setStyle(
            "-fx-background-color: #1D4ED8;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 25 12 25;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        submitButton.setOnMouseEntered(e ->
            submitButton.setStyle(
                "-fx-background-color: #1E40AF;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 25 12 25;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
            )
        );

        submitButton.setOnMouseExited(e ->
            submitButton.setStyle(
                "-fx-background-color: #1D4ED8;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 12 25 12 25;" +
                "-fx-background-radius: 7;" +
                "-fx-cursor: hand;"
            )
        );

        // Reset button
        Button resetButton = new Button("Reset Form");
        resetButton.setPrefHeight(43);
        resetButton.setStyle(
            "-fx-background-color: #E2E8F0;" +
            "-fx-text-fill: #334155;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 22 12 22;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        resetButton.setOnAction(e -> {
            itemName.clear();
            category.setValue(null);
            description.clear();
            location.clear();
            datePicker.setValue(LocalDate.now());
            contact.clear();
            statusLabel.setText("");
        });

        // Submit action
        submitButton.setOnAction(event -> {

            String name = itemName.getText().trim();
            String selectedCategory = category.getValue();
            String itemDescription = description.getText().trim();
            String foundLocation = location.getText().trim();
            String phone = contact.getText().trim();
            LocalDate foundDate = datePicker.getValue();

            if (name.isEmpty() || selectedCategory == null ||
                itemDescription.isEmpty() || foundLocation.isEmpty() ||
                phone.isEmpty() || foundDate == null) {

                showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please fill in all the fields."
                );
                return;
            }

            if (!phone.matches("[0-9]{10}")) {

                showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Contact",
                    "Enter a valid 10-digit contact number."
                );
                return;
            }

            if (foundDate.isAfter(LocalDate.now())) {

                showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Date",
                    "Found date cannot be in the future."
                );
                return;
            }

            try {

                ArrayList<FoundItem> foundItems =
                    FileHandler.loadFoundItems();

                String id = "F-" +
                    UUID.randomUUID().toString()
                    .substring(0, 8).toUpperCase();

                FoundItem foundItem = new FoundItem(
                    id,
                    name,
                    selectedCategory,
                    itemDescription,
                    foundLocation,
                    foundDate.toString(),
                    phone
                );

                foundItems.add(foundItem);

                FileHandler.saveFoundItems(foundItems);

                showAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "Found item registered successfully!\nItem ID: " + id
                );

                itemName.clear();
                category.setValue(null);
                description.clear();
                location.clear();
                datePicker.setValue(LocalDate.now());
                contact.clear();

                statusLabel.setText(
                    "Record saved successfully."
                );

                if (onSaved != null) {
                    onSaved.run();
                }

            } catch (IOException ex) {

                showAlert(
                    Alert.AlertType.ERROR,
                    "File Error",
                    "Unable to save item: " + ex.getMessage()
                );
            }
        });

        // Form layout
        HBox buttonBox = new HBox(
            12, submitButton, resetButton
        );
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        form.getChildren().addAll(
            heading,
            subtitle,
            new Label(" "),
            sectionTitle,

            createLabel("Item Name"),
            itemName,

            createLabel("Category"),
            category,

            createLabel("Description"),
            description,

            createLabel("Found Location"),
            location,

            createLabel("Date Found"),
            datePicker,

            createLabel("Contact Number"),
            contact,
            contactHint,

            new Label(" "),
            buttonBox,
            statusLabel
        );

        page.getChildren().add(form);

        // ================= SCROLL SUPPORT =================

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(page);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);

        scrollPane.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
            ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setPannable(true);

        scrollPane.setStyle(
            "-fx-background: #F4F7FB;" +
            "-fx-background-color: #F4F7FB;"
        );

        return scrollPane;
    }

    // Input styling
    private static void styleField(Control field) {

        field.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #CBD5E1;" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 9px;"
        );
    }

    // Label styling
    private static Label createLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #334155;"
        );

        return label;
    }

    // Alert dialog
    private static void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
