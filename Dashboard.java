
import java.io.IOException;
import java.util.ArrayList;

import javafx.collections.FXCollections;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Dashboard {

    private static Label lostCount;
    private static Label foundCount;
    private static Label matchCount;
    private static BorderPane mainLayout;
    private static ScrollPane dashboardScroll;

    public static Parent createDashboard(Stage stage) {

        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: #F4F7FB;");

        // ================= HEADER =================

        Label heading = new Label("Smart Lost and Found");
        heading.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label subtitle = new Label(
            "College Campus Management System"
        );
        subtitle.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #64748B;"
        );

        VBox headerText = new VBox(6, heading, subtitle);

        Label headerTag = new Label("CAMPUS • LOST & FOUND");
        headerTag.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1E40AF;" +
            "-fx-background-color: #DBEAFE;" +
            "-fx-padding: 9 14 9 14;" +
            "-fx-background-radius: 20;"
        );

        HBox header = new HBox(headerText, headerTag);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(15);
        header.setPadding(new Insets(20, 30, 20, 30));
        header.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: transparent transparent #E2E8F0 transparent;"
        );

        HBox.setHgrow(headerText, Priority.ALWAYS);

        // ================= SIDEBAR =================

        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(28, 20, 25, 20));
        sidebar.setPrefWidth(225);
        sidebar.setStyle("-fx-background-color: #172554;");

        Label appName = new Label("CAMPUS FIND");
        appName.setStyle(
            "-fx-font-size: 21px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: white;"
        );

        Label menuLabel = new Label("MAIN MENU");
        menuLabel.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #93C5FD;"
        );

        Button dashboardBtn = createNavButton("Dashboard");
        Button lostBtn = createNavButton("Report Lost Item");
        Button foundBtn = createNavButton("Report Found Item");
        Button matchesBtn = createNavButton("View Matches");
        Button manageBtn = createNavButton("Manage Items");

        sidebar.getChildren().addAll(
            appName,
            new Label(" "),
            menuLabel,
            dashboardBtn,
            lostBtn,
            foundBtn,
            matchesBtn,
            manageBtn
        );

        // ================= DASHBOARD CONTENT =================

        VBox content = new VBox(20);
        content.setPadding(new Insets(28));
        content.setFillWidth(true);

        Label welcome = new Label("Dashboard Overview");
        welcome.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label description = new Label(
            "Monitor reported items and track automatic matches across your campus."
        );
        description.setStyle(
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #64748B;"
        );

        // ================= STATISTICS CARDS =================

        lostCount = new Label("0");
        foundCount = new Label("0");
        matchCount = new Label("0");

        HBox statistics = new HBox(18);

        VBox lostCard = createCard(
            "TOTAL LOST ITEMS", lostCount, "#DBEAFE", "#2563EB"
        );

        VBox foundCard = createCard(
            "TOTAL FOUND ITEMS", foundCount, "#DCFCE7", "#16A34A"
        );

        VBox matchCard = createCard(
            "POSSIBLE MATCHES", matchCount, "#FEF3C7", "#D97706"
        );

        statistics.getChildren().addAll(
            lostCard, foundCard, matchCard
        );

        HBox.setHgrow(lostCard, Priority.ALWAYS);
        HBox.setHgrow(foundCard, Priority.ALWAYS);
        HBox.setHgrow(matchCard, Priority.ALWAYS);

        // ================= MATCHING TABLE =================

        Label recentTitle = new Label("Automatic Match Results");
        recentTitle.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label tableDescription = new Label(
            "Recently identified lost and found item matches"
        );
        tableDescription.setStyle(
            "-fx-font-size: 12px;" +
            "-fx-text-fill: #64748B;"
        );

        TableView<MatchingEngine.MatchResult> table =
            new TableView<>();

        table.setPlaceholder(
            new Label("No matching records available yet.")
        );

        TableColumn<MatchingEngine.MatchResult, String> lostColumn =
            new TableColumn<>("Lost Item");

        lostColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getLostItem().getItemName()
            )
        );

        TableColumn<MatchingEngine.MatchResult, String> foundColumn =
            new TableColumn<>("Found Item");

        foundColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getFoundItem().getItemName()
            )
        );

        TableColumn<MatchingEngine.MatchResult, String> scoreColumn =
            new TableColumn<>("Match %");

        scoreColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                String.format(
                    "%.2f%%",
                    data.getValue().getScore()
                )
            )
        );

        TableColumn<MatchingEngine.MatchResult, String> statusColumn =
            new TableColumn<>("Status");

        statusColumn.setCellValueFactory(data ->
            new ReadOnlyStringWrapper(
                data.getValue().getStatus()
            )
        );

        statusColumn.setCellFactory(column ->
            new TableCell<MatchingEngine.MatchResult, String>() {

                @Override
                protected void updateItem(String status, boolean empty) {

                    super.updateItem(status, empty);

                    if (empty || status == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(status);

                        if (status.equalsIgnoreCase("Strong Match")) {
                            setStyle(
                                "-fx-text-fill: #15803D;" +
                                "-fx-font-weight: bold;"
                            );
                        } else if (
                            status.equalsIgnoreCase("Possible Match")
                        ) {
                            setStyle(
                                "-fx-text-fill: #D97706;" +
                                "-fx-font-weight: bold;"
                            );
                        } else {
                            setStyle(
                                "-fx-text-fill: #DC2626;" +
                                "-fx-font-weight: bold;"
                            );
                        }
                    }
                }
            }
        );

        lostColumn.setPrefWidth(160);
        foundColumn.setPrefWidth(160);
        scoreColumn.setPrefWidth(120);
        statusColumn.setPrefWidth(150);

        table.getColumns().addAll(
            lostColumn,
            foundColumn,
            scoreColumn,
            statusColumn
        );

        table.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setFixedCellSize(42);
        table.setPrefHeight(300);
        table.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: #E2E8F0;" +
            "-fx-border-radius: 10;"
        );

        VBox tableSection = new VBox(
            8,
            recentTitle,
            tableDescription,
            table
        );

        content.getChildren().addAll(
            welcome,
            description,
            statistics,
            tableSection
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        // ================= NAVIGATION ACTIONS =================

        dashboardBtn.setOnAction(e -> {
            mainLayout.setCenter(dashboardScroll);
        });

        lostBtn.setOnAction(e ->
            mainLayout.setCenter(
                LostItemForm.createForm(() -> refreshDashboard(table))
            )
        );

        foundBtn.setOnAction(e ->
            mainLayout.setCenter(
                FoundItemForm.createForm(() -> refreshDashboard(table))
            )
        );

        matchesBtn.setOnAction(e ->
            mainLayout.setCenter(
                MatchesView.createView(() ->
                    mainLayout.setCenter(dashboardScroll)
                )
            )
        );

        manageBtn.setOnAction(e ->
            mainLayout.setCenter(
                ManageItemsView.createView(() ->
                    mainLayout.setCenter(dashboardScroll)
                )
            )
        );

        // ================= SCROLLABLE DASHBOARD =================

        dashboardScroll = new ScrollPane();
        dashboardScroll.setContent(content);
        dashboardScroll.setFitToWidth(true);
        dashboardScroll.setFitToHeight(false);
        dashboardScroll.setHbarPolicy(
            ScrollPane.ScrollBarPolicy.NEVER
        );
        dashboardScroll.setVbarPolicy(
            ScrollPane.ScrollBarPolicy.AS_NEEDED
        );
        dashboardScroll.setPannable(true);
        dashboardScroll.setStyle(
            "-fx-background: #F4F7FB;" +
            "-fx-background-color: #F4F7FB;"
        );

        // ================= MAIN LAYOUT =================

        mainLayout.setTop(header);
        mainLayout.setLeft(sidebar);
        mainLayout.setCenter(dashboardScroll);

        refreshDashboard(table);

        return mainLayout;
    }

    // ================= NAVIGATION BUTTON =================

    private static Button createNavButton(String name) {

        Button button = new Button(name);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(48);
        button.setAlignment(Pos.CENTER_LEFT);

        String normalStyle =
            "-fx-background-color: #1E3A8A;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 15 12 15;" +
            "-fx-background-radius: 8;";

        String hoverStyle =
            "-fx-background-color: #3155A5;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 12 15 12 15;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;";

        button.setStyle(normalStyle);

        button.setOnMouseEntered(e ->
            button.setStyle(hoverStyle)
        );

        button.setOnMouseExited(e ->
            button.setStyle(normalStyle)
        );

        return button;
    }

    // ================= STATISTICS CARD =================

    private static VBox createCard(
            String title,
            Label value,
            String backgroundColor,
            String accentColor) {

        value.setStyle(
            "-fx-font-size: 32px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #172554;"
        );

        Label cardTitle = new Label(title);
        cardTitle.setStyle(
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #475569;"
        );

        VBox card = new VBox(15, cardTitle, value);

        card.setPadding(new Insets(22));
        card.setPrefWidth(200);
        card.setMinHeight(125);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
            "-fx-background-color: " + backgroundColor + ";" +
            "-fx-border-color: " + accentColor + ";" +
            "-fx-border-width: 0 0 0 4;" +
            "-fx-background-radius: 10;" +
            "-fx-border-radius: 10;"
        );

        return card;
    }

    // ================= REFRESH DASHBOARD =================

    public static void refreshDashboard(
            TableView<MatchingEngine.MatchResult> table) {

        try {

            ArrayList<LostItem> lostItems =
                FileHandler.loadLostItems();

            ArrayList<FoundItem> foundItems =
                FileHandler.loadFoundItems();

            ArrayList<MatchingEngine.MatchResult> matches =
                MatchingEngine.findMatches(
                    lostItems,
                    foundItems
                );

            lostCount.setText(
                String.valueOf(lostItems.size())
            );

            foundCount.setText(
                String.valueOf(foundItems.size())
            );

            matchCount.setText(
                String.valueOf(matches.size())
            );

            table.setItems(
                FXCollections.observableArrayList(matches)
            );

        } catch (IOException e) {

            showMessage(
                "File Error",
                "Unable to load item records: " + e.getMessage()
            );
        }
    }

    // ================= INFORMATION DIALOG =================

    private static void showMessage(
            String title,
            String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
