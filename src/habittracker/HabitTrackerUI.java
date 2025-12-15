package habittracker;




// HabitTrackerUI.java - JavaFX UI with External CSS

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

class HabitTrackerUI {
    private HabitTracker tracker;
    private VBox habitListContainer;
    private StatisticsService statsService;
    private ScrollPane scrollPane;


    public HabitTrackerUI() {
        tracker = new HabitTracker();
        statsService = new StatisticsService();

        // Add observers
        tracker.addObserver(new NotificationService());
        tracker.addObserver(statsService);
        tracker.addObserver(new StreakService());
    }

    public void start(Stage primaryStage) {
        primaryStage.setTitle("Habit Tracker - CSS 217 Project");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.getStyleClass().add("main-background");

        // Header
        VBox header = createHeader();
        root.setTop(header);

        // Main content
        scrollPane = new ScrollPane();
        scrollPane.getStyleClass().add("scroll-pane");
        habitListContainer = new VBox(15);
        habitListContainer.getStyleClass().add("habit-list-container");
        scrollPane.setContent(habitListContainer);
        scrollPane.setFitToWidth(true);
        root.setCenter(scrollPane);

        // Bottom controls
        HBox controls = createControls();
        root.setBottom(controls);

        Scene scene = new Scene(root, 900, 700);

        // Load CSS file
        String css = getClass().getResource("style.css").toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
        primaryStage.show();

        // Add some sample habits
        addSampleHabits();
    }

    private VBox createHeader() {
        VBox header = new VBox(10);
        header.getStyleClass().add("header-container");

        Label title = new Label("🎯 Habit Tracker");
        title.getStyleClass().add("main-title");

        Label subtitle = new Label("Build better habits, one day at a time");
        subtitle.getStyleClass().add("subtitle");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private HBox createControls() {
        HBox controls = new HBox(15);
        controls.getStyleClass().add("controls-container");

        Button addButton = new Button("➕ Add New Habit");
        addButton.getStyleClass().add("large-primary-button");
        addButton.setOnAction(e -> showAddHabitDialog());

        Button statsButton = new Button("📊 Statistics");
        statsButton.getStyleClass().add("stats-button");
        statsButton.setOnAction(e -> showStatistics());

        Button resetAllButton = new Button("🔄 Reset All");
        resetAllButton.getStyleClass().add("danger-button");
        resetAllButton.setOnAction(e -> resetAllHabits());

        controls.getChildren().addAll(addButton, statsButton, resetAllButton);
        return controls;
    }

    private void showAddHabitDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("Add New Habit");

        VBox form = new VBox(15);
        form.setPadding(new Insets(20));
        form.getStyleClass().add("dialog-container");

        Label nameLabel = new Label("Habit Name:");
        nameLabel.getStyleClass().add("form-label");
        TextField nameField = new TextField();
        nameField.setPromptText("e.g., Morning Exercise");

        Label descLabel = new Label("Description:");
        descLabel.getStyleClass().add("form-label");
        TextField descField = new TextField();
        descField.setPromptText("e.g., 30 minutes workout");

        Label typeLabel = new Label("Habit Type:");
        typeLabel.getStyleClass().add("form-label");
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Daily", "Weekly", "Timed", "Count");
        typeCombo.setValue("Daily");

        Label valueLabel = new Label("Target Value (for Timed/Count):");
        valueLabel.getStyleClass().add("form-label");
        TextField valueField = new TextField();
        valueField.setPromptText("e.g., 60 for minutes or 10 for count");
        valueField.setDisable(true);

        typeCombo.setOnAction(e -> {
            String type = typeCombo.getValue();
            valueField.setDisable(!type.equals("Timed") && !type.equals("Count"));
        });

        CheckBox reminderCheck = new CheckBox("Add Reminder");
        TextField reminderField = new TextField();
        reminderField.setPromptText("e.g., 08:00 AM");
        reminderField.setDisable(true);
        reminderCheck.setOnAction(e -> reminderField.setDisable(!reminderCheck.isSelected()));

        CheckBox statsCheck = new CheckBox("Track Statistics");
        statsCheck.setSelected(true);

        CheckBox streakCheck = new CheckBox("Track Streak");
        streakCheck.setSelected(true);

        Button createButton = new Button("Create Habit");
        createButton.getStyleClass().add("primary-button");
        createButton.setOnAction(e -> {
            String name = nameField.getText();
            String desc = descField.getText();
            String type = typeCombo.getValue();

            if (name.isEmpty()) {
                showAlert("Error", "Please enter a habit name");
                return;
            }

            int value = 0;
            if (type.equals("Timed") || type.equals("Count")) {
                try {
                    value = Integer.parseInt(valueField.getText());
                } catch (NumberFormatException ex) {
                    showAlert("Error", "Please enter a valid number for target value");
                    return;
                }
            }

            Habit habit = HabitFactory.createHabit(type, name, desc, value);

            if (reminderCheck.isSelected() && !reminderField.getText().isEmpty()) {
                habit = new ReminderHabitDecorator(habit, reminderField.getText());
            }

            if (statsCheck.isSelected()) {
                habit = new StatisticHabitDecorator(habit);
            }

            if (streakCheck.isSelected()) {
                habit = new StreakHabitDecorator(habit);
            }

            tracker.addHabit(habit);
            refreshHabitList();
            dialog.close();
        });

        form.getChildren().addAll(
                nameLabel, nameField,
                descLabel, descField,
                typeLabel, typeCombo,
                valueLabel, valueField,
                new Separator(),
                reminderCheck, reminderField,
                statsCheck, streakCheck,
                new Separator(),
                createButton
        );
        ScrollPane scrollPane = new ScrollPane(form);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        Scene scene = new Scene(scrollPane, 420, 550);
        scene.getStylesheets().add(
                getClass().getResource("style.css").toExternalForm()
        );

        dialog.initOwner(habitListContainer.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);

        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private void refreshHabitList() {
        double pos = scrollPane.getVvalue();   // сохранить скролл

        habitListContainer.getChildren().clear();
        for (Habit habit : tracker.getHabits()) {
            habitListContainer.getChildren().add(createHabitCard(habit));
        }

        javafx.application.Platform.runLater(() -> scrollPane.setVvalue(pos)); // вернуть скролл
    }

    private HBox createHabitCard(Habit habit) {
        HBox card = new HBox(15);
        card.getStyleClass().add("habit-card");

        VBox info = new VBox(5);
        info.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label nameLabel = new Label(habit.getName());
        nameLabel.getStyleClass().add("habit-name");

        Label typeLabel = new Label("Type: " + habit.getType());
        typeLabel.getStyleClass().add("habit-type");

        Label descLabel = new Label(habit.getDescription());
        descLabel.getStyleClass().add("habit-description");

        info.getChildren().addAll(nameLabel, typeLabel, descLabel);

        VBox actions = new VBox(10);
        actions.getStyleClass().add("actions-container");

        Label statusLabel = new Label(habit.isCompletedToday() ? "✅ Done" : "⏳ Pending");
        if (habit.isCompletedToday()) {
            statusLabel.getStyleClass().add("status-completed");
        } else {
            statusLabel.getStyleClass().add("status-pending");
        }

        Button completeButton = new Button("✓ Complete");
        completeButton.getStyleClass().add("success-button");
        completeButton.setDisable(habit.isCompletedToday());
        completeButton.setOnAction(e -> {
            tracker.completeHabit(habit);
            refreshHabitList();
        });

        Button resetButton = new Button("↺ Reset");
        resetButton.getStyleClass().add("secondary-button");
        resetButton.setOnAction(e -> {
            tracker.resetHabit(habit);
            refreshHabitList();
        });

        Button deleteButton = new Button("🗑 Delete");
        deleteButton.getStyleClass().add("danger-button");
        deleteButton.setOnAction(e -> {
            tracker.removeHabit(habit);
            refreshHabitList();
        });

        actions.getChildren().addAll(statusLabel, completeButton, resetButton, deleteButton);

        card.getChildren().addAll(info, actions);
        return card;
    }

    private void showStatistics() {
        Stage stage = new Stage();
        stage.setTitle("Statistics");

        stage.initOwner(habitListContainer.getScene().getWindow());
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setResizable(false);

        VBox root = new VBox(20);
        root.getStyleClass().add("stats-window");

        Label title = new Label("📊 Habit Statistics");
        title.getStyleClass().add("stats-title");

        // Cards row
        HBox cardsRow = new HBox(15);

        VBox totalHabitsCard = createStatCard(
                "Total Habits",
                String.valueOf(tracker.getHabits().size())
        );

        VBox totalCompletionsCard = createStatCard(
                "Total Completions",
                String.valueOf(statsService.getTotal())
        );

        cardsRow.getChildren().addAll(totalHabitsCard, totalCompletionsCard);

        long completedToday = tracker.getHabits().stream()
                .filter(Habit::isCompletedToday)
                .count();

        VBox todayCard = new VBox(8);
        todayCard.getStyleClass().addAll("stat-card", "stat-highlight");

        Label todayLabel = new Label("Completed Today");
        todayLabel.getStyleClass().add("stat-label");

        Label todayValue = new Label(String.valueOf(completedToday));
        todayValue.getStyleClass().add("stat-value");

        todayCard.getChildren().addAll(todayLabel, todayValue);

        // Buttons
        HBox buttons = new HBox(15);
        buttons.getStyleClass().add("stats-buttons");

        Button clearBtn = new Button("Clear Statistics");
        clearBtn.getStyleClass().add("danger-button");
        clearBtn.setOnAction(e -> {
            statsService.reset();
            stage.close();
        });

        Button closeBtn = new Button("Close");
        closeBtn.getStyleClass().add("primary-button");
        closeBtn.setOnAction(e -> stage.close());

        buttons.getChildren().addAll(clearBtn, closeBtn);

        root.getChildren().addAll(
                title,
                new Separator(),
                cardsRow,
                todayCard,
                new Separator(),
                buttons
        );

        Scene scene = new Scene(root, 420, 420);
        scene.getStylesheets().add(
                getClass().getResource("style.css").toExternalForm()
        );



        stage.setScene(scene);
        stage.show();
    }
    private VBox createStatCard(String labelText, String valueText) {
        VBox card = new VBox(5);
        card.getStyleClass().add("stat-card");

        Label label = new Label(labelText);
        label.getStyleClass().add("stat-label");

        Label value = new Label(valueText);
        value.getStyleClass().add("stat-value");

        card.getChildren().addAll(label, value);
        return card;
    }



    private void resetAllHabits() {
        for (Habit habit : tracker.getHabits()) {
            tracker.resetHabit(habit);
        }
        refreshHabitList();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void addSampleHabits() {
        Habit habit1 = HabitFactory.createHabit("Daily", "Morning Meditation",
                "10 minutes meditation", 0);
        habit1 = new StreakHabitDecorator(new StatisticHabitDecorator(habit1));
        tracker.addHabit(habit1);

        Habit habit2 = HabitFactory.createHabit("Timed", "Reading",
                "Read educational books", 60);
        habit2 = new ReminderHabitDecorator(new StatisticHabitDecorator(habit2), "08:00 PM");
        tracker.addHabit(habit2);

        Habit habit3 = HabitFactory.createHabit("Count", "Drink Water",
                "Stay hydrated", 8);
        habit3 = new StatisticHabitDecorator(habit3);
        tracker.addHabit(habit3);

        refreshHabitList();
    }
}