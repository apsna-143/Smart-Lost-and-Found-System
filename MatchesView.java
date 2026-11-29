import javafx.scene.control.ScrollPane;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;

import javafx.beans.property.SimpleStringProperty;

public class MatchesView {

    private static ArrayList<MatchingEngine.MatchResult> allMatches;

    private static Label totalCount;
    private static Label strongCount;
    private static Label possibleCount;

    private static TableView<MatchingEngine.MatchResult> table;
    private static TextField searchField;
    private static ComboBox<String> statusFilter;

    public static Parent createView(Runnable onBack) {

        // Main layout
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #F4F7FB;");

        // Heading
        Label title = new Label("Smart Matching Results");
        title.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
            "Review and track automatically identified lost and found item matches."
        );
        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #64748B;"
        );

        // Statistics
        totalCount = new Label("0");
        strongCount = new Label("0");
        possibleCount = new Label("0");

        HBox statistics = new HBox(15,
            createCard("TOTAL MATCHES", totalCount, "#DBEAFE"),
            createCard("STRONG MATCHES", strongCount, "#DCFCE7"),
            createCard("POSSIBLE MATCHES", possibleCount, "#FEF3C7")
        );

        statistics.setAlignment(Pos.CENTER_LEFT);

        // Search and filter
        Label filterTitle = new Label("Search and Filter Matches");
        filterTitle.setStyle(
            "-fx-font-size: 17px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        searchField = new TextField();
        searchField.setPromptText(
            "Search item name, category or location..."
        );
        searchField.setPrefHeight(38);
        searchField.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #CBD5E1;" +
            "-fx-border-radius: 7;" +
            "-fx-background-radius: 7;" +
            "-fx-font-size: 13px;"
        );

        statusFilter = new ComboBox<>(
            FXCollections.observableArrayList(
                "All Statuses",
                "Strong Match",
                "Possible Match"
            )
        );

        statusFilter.setValue("All Statuses");
        statusFilter.setPrefHeight(38);
        statusFilter.setPrefWidth(170);

        HBox filterBox = new HBox(12,
            searchField,
            statusFilter
        );

        HBox.setHgrow(searchField, Priority.ALWAYS);

        // Table heading
        Label tableTitle = new Label("Matching Records");
        tableTitle.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label tableSubtitle = new Label(
            "Items identified by the automatic matching engine."
        );
        tableSubtitle.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #64748B;"
        );

        // Table
        table = new TableView<>();

        TableColumn<MatchingEngine.MatchResult, String> lostColumn =
            new TableColumn<>("Lost Item");

        lostColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getLostItem().getItemName()
            )
        );

        TableColumn<MatchingEngine.MatchResult, String> foundColumn =
            new TableColumn<>("Found Item");

        foundColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getFoundItem().getItemName()
            )
        );

        TableColumn<MatchingEngine.MatchResult, String> categoryColumn =
            new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getLostItem().getCategory()
            )
        );

        TableColumn<MatchingEngine.MatchResult, String> locationColumn =
            new TableColumn<>("Lost Location");

        locationColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getLostItem().getLocation()
            )
        );

        TableColumn<MatchingEngine.MatchResult, String> scoreColumn =
            new TableColumn<>("Match %");

        scoreColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                String.format(
                    Locale.US,
                    "%.2f%%",
                    data.getValue().getScore()
                )
            )
        );

        TableColumn<MatchingEngine.MatchResult, String> statusColumn =
            new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getStatus()
            )
        );

        table.getColumns().addAll(
            lostColumn,
            foundColumn,
            categoryColumn,
            locationColumn,
            scoreColumn,
            statusColumn
        );

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPrefHeight(350);
        table.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;"
        );

        // Result count
        Label resultLabel = new Label();
        resultLabel.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #64748B;"
        );

        // Refresh button
        Button refreshButton = new Button("Refresh");
        refreshButton.setStyle(
            "-fx-background-color: #2563EB;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        // Back button
        Button backButton = new Button("Back to Dashboard");
        backButton.setStyle(
            "-fx-background-color: #172554;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-background-radius: 7;" +
            "-fx-cursor: hand;"
        );

        // Search and filter actions
        searchField.textProperty().addListener(
            (observable, oldValue, newValue) ->
                applyFilters(resultLabel)
        );

        statusFilter.setOnAction(e ->
            applyFilters(resultLabel)
        );

        refreshButton.setOnAction(e ->
            loadMatches(resultLabel)
        );

        backButton.setOnAction(e -> {
            if (onBack != null) {
                onBack.run();
            }
        });

        HBox actions = new HBox(
            12, refreshButton, backButton
        );

        actions.setAlignment(Pos.CENTER_RIGHT);

        // Add components
        layout.getChildren().addAll(
            title,
            subtitle,
            statistics,
            filterTitle,
            filterBox,
            tableTitle,
            tableSubtitle,
            table,
            resultLabel,
            actions
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        // Initial data loading
        loadMatches(resultLabel);

        // Scroll support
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

    // Create statistics card
    private static VBox createCard(
            String title, Label value, String color) {

        Label cardTitle = new Label(title);
        cardTitle.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #475569;"
        );

        value.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        VBox card = new VBox(12, cardTitle, value);

        card.setPadding(new Insets(20));
        card.setPrefWidth(210);
        card.setMinHeight(110);
        card.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 12;"
        );

        return card;
    }

    // Load latest matches from files
    private static void loadMatches(Label resultLabel) {

        try {

            allMatches = MatchingEngine.findMatches(
                FileHandler.loadLostItems(),
                FileHandler.loadFoundItems()
            );

            updateStatistics();

            applyFilters(resultLabel);

        } catch (IOException ex) {

            allMatches = new ArrayList<>();

            updateStatistics();

            table.setItems(
                FXCollections.observableArrayList()
            );

            resultLabel.setText(
                "Unable to load matching records: " +
                ex.getMessage()
            );
        }
    }

    // Update statistics
    private static void updateStatistics() {

        int total = allMatches.size();

        long strong = allMatches.stream()
            .filter(m -> m.getStatus().equals("Strong Match"))
            .count();

        long possible = allMatches.stream()
            .filter(m -> m.getStatus().equals("Possible Match"))
            .count();

        totalCount.setText(String.valueOf(total));
        strongCount.setText(String.valueOf(strong));
        possibleCount.setText(String.valueOf(possible));
    }

    // Apply search and status filters
    private static void applyFilters(Label resultLabel) {

        if (allMatches == null) {
            return;
        }

        String search = searchField.getText()
            .trim().toLowerCase(Locale.ROOT);

        String selectedStatus = statusFilter.getValue();

        List<MatchingEngine.MatchResult> filtered =
            allMatches.stream()
                .filter(match -> {

                    String lost = match.getLostItem()
                        .getItemName().toLowerCase(Locale.ROOT);

                    String found = match.getFoundItem()
                        .getItemName().toLowerCase(Locale.ROOT);

                    String category = match.getLostItem()
                        .getCategory().toLowerCase(Locale.ROOT);

                    String location = match.getLostItem()
                        .getLocation().toLowerCase(Locale.ROOT);

                    return lost.contains(search) ||
                           found.contains(search) ||
                           category.contains(search) ||
                           location.contains(search);
                })
                .filter(match ->
                    selectedStatus.equals("All Statuses") ||
                    match.getStatus().equals(selectedStatus)
                )
                .collect(Collectors.toList());

        table.setItems(
            FXCollections.observableArrayList(filtered)
        );

        resultLabel.setText(
            "Showing " + filtered.size() +
            " of " + allMatches.size() + " matching records."
        );
    }
}
