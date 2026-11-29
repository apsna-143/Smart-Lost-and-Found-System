

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;


public class ManageItemsView {

    public static Parent createView(Runnable onBack) {

        // Main layout
        VBox layout = new VBox(22);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        // Heading
        Label title = new Label("Manage Items");
        title.setStyle(
            "-fx-font-size: 27px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
            "Manage, search and organize all reported campus items."
        );
        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #64748B;"
        );

        VBox headingBox = new VBox(7, title, subtitle);

        // Statistic labels
        Label totalValue = createValueLabel();
        Label lostValue = createValueLabel();
        Label foundValue = createValueLabel();

        HBox stats = new HBox(15,
            createCard("TOTAL ITEMS", totalValue, "#DBEAFE"),
            createCard("LOST ITEMS", lostValue, "#FEF3C7"),
            createCard("FOUND ITEMS", foundValue, "#DCFCE7")
        );

        // Search field
        TextField searchField = new TextField();
        searchField.setPromptText(
            "Search by item name, category or location..."
        );
        searchField.setPrefHeight(42);
        searchField.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #CBD5E1;" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;" +
            "-fx-padding: 10;"
        );
        HBox.setHgrow(searchField, Priority.ALWAYS);

        // Buttons
        Button searchButton = createButton("Search", "#2563EB");
        Button showAllButton = createButton("Show All", "#475569");

        // Filter
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(
            "All Items", "Lost Items", "Found Items"
        );
        typeBox.setValue("All Items");
        typeBox.setPrefHeight(40);
        typeBox.setPrefWidth(150);

        HBox searchBox = new HBox(
            10, searchField, searchButton, showAllButton
        );
        searchBox.setAlignment(Pos.CENTER_LEFT);

        HBox filterBox = new HBox(
            10, new Label("Filter Records:"), typeBox
        );
        filterBox.setAlignment(Pos.CENTER_LEFT);

        // Table
        Label tableTitle = new Label("Item Records");
        tableTitle.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label tableSubtitle = new Label(
            "Select a record to delete it from the system."
        );
        tableSubtitle.setStyle("-fx-text-fill: #64748B;");

        TableView<Object> table = new TableView<>();

        ObservableList<Object> displayedItems =
            FXCollections.observableArrayList();

        TableColumn<Object, String> idColumn =
            new TableColumn<>("ITEM ID");

        idColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue() instanceof LostItem
                ? ((LostItem) data.getValue()).getId()
                : ((FoundItem) data.getValue()).getId()
            )
        );

        TableColumn<Object, String> nameColumn =
            new TableColumn<>("ITEM NAME");

        nameColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue() instanceof LostItem
                ? ((LostItem) data.getValue()).getItemName()
                : ((FoundItem) data.getValue()).getItemName()
            )
        );

        TableColumn<Object, String> categoryColumn =
            new TableColumn<>("CATEGORY");

        categoryColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue() instanceof LostItem
                ? ((LostItem) data.getValue()).getCategory()
                : ((FoundItem) data.getValue()).getCategory()
            )
        );

        TableColumn<Object, String> locationColumn =
            new TableColumn<>("LOCATION");

        locationColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue() instanceof LostItem
                ? ((LostItem) data.getValue()).getLocation()
                : ((FoundItem) data.getValue()).getLocation()
            )
        );

        TableColumn<Object, String> typeColumn =
            new TableColumn<>("RECORD TYPE");

        typeColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue() instanceof LostItem
                ? "Lost"
                : "Found"
            )
        );

        idColumn.setPrefWidth(150);
        nameColumn.setPrefWidth(170);
        categoryColumn.setPrefWidth(140);
        locationColumn.setPrefWidth(170);
        typeColumn.setPrefWidth(120);

        table.getColumns().addAll(
            idColumn, nameColumn, categoryColumn,
            locationColumn, typeColumn
        );

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setItems(displayedItems);
        table.setPlaceholder(
            new Label("No item records found.")
        );
        table.setPrefHeight(350);
        table.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #E2E8F0;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;"
        );

        // Load records and update statistics
        Runnable loadItems = () -> {

            try {
                ArrayList<LostItem> lostItems =
                    FileHandler.loadLostItems();

                ArrayList<FoundItem> foundItems =
                    FileHandler.loadFoundItems();

                totalValue.setText(
                    String.valueOf(
                        lostItems.size() + foundItems.size()
                    )
                );

                lostValue.setText(
                    String.valueOf(lostItems.size())
                );

                foundValue.setText(
                    String.valueOf(foundItems.size())
                );

                displayedItems.clear();

                if ("All Items".equals(typeBox.getValue()) ||
                    "Lost Items".equals(typeBox.getValue())) {

                    displayedItems.addAll(lostItems);
                }

                if ("All Items".equals(typeBox.getValue()) ||
                    "Found Items".equals(typeBox.getValue())) {

                    displayedItems.addAll(foundItems);
                }

            } catch (IOException ex) {
                showAlert(
                    Alert.AlertType.ERROR,
                    "File Error",
                    "Unable to load records: " + ex.getMessage()
                );
            }
        };

        // Search functionality
        Runnable searchItems = () -> {

            String keyword = searchField.getText()
                .trim().toLowerCase();

            loadItems.run();

            if (!keyword.isEmpty()) {

                displayedItems.removeIf(item -> {

                    String name;
                    String category;
                    String location;

                    if (item instanceof LostItem) {

                        LostItem lost = (LostItem) item;

                        name = lost.getItemName();
                        category = lost.getCategory();
                        location = lost.getLocation();

                    } else {

                        FoundItem found = (FoundItem) item;

                        name = found.getItemName();
                        category = found.getCategory();
                        location = found.getLocation();
                    }

                    return !name.toLowerCase().contains(keyword)
                        && !category.toLowerCase().contains(keyword)
                        && !location.toLowerCase().contains(keyword);
                });
            }
        };

        searchButton.setOnAction(e -> searchItems.run());

        searchField.setOnAction(e -> searchItems.run());

        typeBox.setOnAction(e -> searchItems.run());

        showAllButton.setOnAction(e -> {
            searchField.clear();
            typeBox.setValue("All Items");
            loadItems.run();
        });

        // Delete functionality
        Button deleteButton =
            createButton("Delete Selected", "#DC2626");

        deleteButton.setOnAction(e -> {

            Object selected =
                table.getSelectionModel().getSelectedItem();

            if (selected == null) {

                showAlert(
                    Alert.AlertType.WARNING,
                    "No Selection",
                    "Please select an item before deleting."
                );

                return;
            }

            Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
            );

            confirmation.setTitle("Confirm Deletion");
            confirmation.setHeaderText("Delete Selected Item");
            confirmation.setContentText(
                "Are you sure you want to permanently delete this record?"
            );

            if (confirmation.showAndWait()
                    .orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }

            try {

                if (selected instanceof LostItem) {

                    LostItem selectedItem = (LostItem) selected;

                    ArrayList<LostItem> items =
                        FileHandler.loadLostItems();

                    items.removeIf(item ->
                        item.getId().equals(selectedItem.getId())
                    );

                    FileHandler.saveLostItems(items);

                } else {

                    FoundItem selectedItem = (FoundItem) selected;

                    ArrayList<FoundItem> items =
                        FileHandler.loadFoundItems();

                    items.removeIf(item ->
                        item.getId().equals(selectedItem.getId())
                    );

                    FileHandler.saveFoundItems(items);
                }

                searchItems.run();

                showAlert(
                    Alert.AlertType.INFORMATION,
                    "Success",
                    "The selected item was deleted successfully."
                );

            } catch (IOException ex) {

                showAlert(
                    Alert.AlertType.ERROR,
                    "Deletion Error",
                    ex.getMessage()
                );
            }
        });

        // Bottom buttons
        Button backButton =
            createButton("Back to Dashboard", "#172554");

        backButton.setOnAction(e -> onBack.run());

        HBox bottomBox = new HBox(
            12, deleteButton, backButton
        );
        bottomBox.setAlignment(Pos.CENTER_RIGHT);

        // Assemble layout
        VBox tableSection = new VBox(
            10, tableTitle, tableSubtitle, table
        );

        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(tableSection, Priority.ALWAYS);

        layout.getChildren().addAll(
            headingBox,
            stats,
            searchBox,
            filterBox,
            tableSection,
            bottomBox
        );

        loadItems.run();

ScrollPane scrollPane = new ScrollPane();
scrollPane.setContent(layout);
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

    // Statistic card
    private static VBox createCard(
        String title, Label value, String color
    ) {

        Label heading = new Label(title);
        heading.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #475569;"
        );

        value.setStyle(
            "-fx-font-size: 29px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        VBox card = new VBox(12, heading, value);

        card.setPadding(new Insets(18));
        card.setPrefWidth(210);
        card.setMinHeight(105);
        card.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 12;"
        );

        return card;
    }

    private static Label createValueLabel() {
        return new Label("0");
    }

    // Styled button
    private static Button createButton(
        String text, String color
    ) {

        Button button = new Button(text);

        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 11px 18px;" +
            "-fx-background-radius: 7;"
        );

        button.setCursor(javafx.scene.Cursor.HAND);

        return button;
    }

    // Alert dialog
    private static void showAlert(
        Alert.AlertType type,
        String title,
        String message
    ) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
