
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

public class LostItemForm {

    public static Parent createForm(Runnable onSaved) {

        // Main background
        VBox page = new VBox();
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(30));
        page.setStyle("-fx-background-color: #F4F7FB;");

        // Form container
        VBox form = new VBox(13);
        form.setPadding(new Insets(30));
        form.setMaxWidth(700);
        form.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: #E2E8F0;" +
            "-fx-border-radius: 14;"
        );

        // Heading
        Label heading = new Label("Report a Lost Item");
        heading.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
            "Provide accurate details to help us find your lost belonging."
        );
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
        TextField nameField = new TextField();
        nameField.setPromptText("Enter item name");
        styleField(nameField);

        // Category
        ComboBox<String> categoryBox = new ComboBox<>(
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

        categoryBox.setPromptText("Select item category");
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        styleField(categoryBox);

        // Description
        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText(
            "Describe the item, including colour, brand and special marks..."
        );
        descriptionField.setPrefRowCount(4);
        descriptionField.setWrapText(true);
        descriptionField.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #CBD5E1;" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 13px;"
        );

        // Location
        TextField locationField = new TextField();
        locationField.setPromptText(
            "Example: Library, CSE Block, Cafeteria"
        );
        styleField(locationField);

        // Date
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        styleField(datePicker);

        // Contact
        TextField contactField = new TextField();
        contactField.setPromptText("Enter 10-digit contact number");
        styleField(contactField);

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
        Button submitButton = new Button("Submit Lost Item");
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
            nameField.clear();
            categoryBox.setValue(null);
            descriptionField.clear();
            locationField.clear();
            contactField.clear();
            datePicker.setValue(LocalDate.now());
            statusLabel.setText("");
        });

        // Submit action
        submitButton.setOnAction(e -> {

            String name = nameField.getText().trim();
            String category = categoryBox.getValue();
            String description =
                descriptionField.getText().trim();
            String location = locationField.getText().trim();
            String contact = contactField.getText().trim();
            LocalDate date = datePicker.getValue();

            if (name.isEmpty() || category == null ||
                description.isEmpty() || location.isEmpty() ||
                contact.isEmpty() || date == null) {

                showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please fill in all the fields."
                );
                return;
            }

            if (!contact.matches("[0-9]{10}")) {

                showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Contact",
                    "Enter a valid 10-digit contact number."
                );
                return;
            }

            if (date.isAfter(LocalDate.now())) {

                showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Date",
                    "Lost date cannot be in the future."
                );
                return;
            }

            try {

                ArrayList<LostItem> items =
                    FileHandler.loadLostItems();

                String id = "L-" +
                    UUID.randomUUID().toString()
                    .substring(0, 8).toUpperCase();

                LostItem item = new LostItem(
                    id,
                    name,
                    category,
                    description,
                    location,
                    date.toString(),
                    contact
                );

                items.add(item);

                FileHandler.saveLostItems(items);

                showAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "Lost item registered successfully!\nItem ID: " + id
                );

                nameField.clear();
                categoryBox.setValue(null);
                descriptionField.clear();
                locationField.clear();
                contactField.clear();
                datePicker.setValue(LocalDate.now());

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
                    "Unable to save record: " + ex.getMessage()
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
            nameField,

            createLabel("Category"),
            categoryBox,

            createLabel("Description"),
            descriptionField,

            createLabel("Lost Location"),
            locationField,

            createLabel("Lost Date"),
            datePicker,

            createLabel("Contact Number"),
            contactField,
            contactHint,

            new Label(" "),
            buttonBox,
            statusLabel
        );

        page.getChildren().add(form);

        ScrollPane scrollPane = new ScrollPane(page);
        scrollPane.setFitToWidth(true);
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
