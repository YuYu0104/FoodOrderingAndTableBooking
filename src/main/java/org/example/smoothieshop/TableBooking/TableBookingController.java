/*package org.example.smoothieshop.TableBooking;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TableBookingController {

    @FXML private GridPane tableGrid;
    @FXML private Label selectedTableLabel;
    @FXML private DatePicker datePicker;
    @FXML private Spinner<Integer> hourSpinner;
    @FXML private Spinner<Integer> hoursSpinner;
    @FXML private Button bookButton;
    @FXML private TextField customerNameField;
    @FXML private TextField phoneNumberField;
    @FXML private ImageView carouselImageView;
    @FXML private HBox indicatorBox;
    @FXML private Button prevBtn;
    @FXML private Button nextBtn;

    private DatabaseHelper db;
    private List<TableItem> tables = new ArrayList<>();
    private TableItem selected = null;//Defines when the user clicks on a table.
    private List<Image> carouselImages = new ArrayList<>();
    private int currentCarouselIndex = 0;
    private Timeline carouselTimeline;// Automatically resize images
    private static final double IMAGE_WIDTH = 1339.0;
    private static final double IMAGE_HEIGHT = 270.0;

    @FXML
    public void initialize() {
        System.out.println("Initializing Test2 controller...");

        try {
            initializeCarousel();//show photo
            initializeSpinners();//check spinner number
            initializeDatabase();//Get the table from the database.
            initializeDatePicker();//datepicker choose today and next 7 day
            setupCarouselNavigation();//button pre and next for image
            initializeCustomerFields();//check phone number

            System.out.println("Test2 controller initialized successfully");
        } catch (Exception e) {
            System.err.println("Error during initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //spinner's value check(9am to 5 pm) 1 to 3
    private void initializeSpinners() {
        if (hourSpinner != null) {
            hourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(9, 17, 9));//min,max,start
            hourSpinner.valueProperty().addListener((obs, oldVal, newVal) -> refreshTableAvailability());//The refreshTableAvailability() method will be called every time the Spinner value changes.
        }
        if (hoursSpinner != null) {
            // Change max duration from 8 to 3 hours
            hoursSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 3, 2));
            hoursSpinner.valueProperty().addListener((obs, oldVal, newVal) -> refreshTableAvailability());
        }
    }

    //Get tables from the database
    private void initializeDatabase() {
        db = new DatabaseHelper();
        db.init();

        // Delete expired bookings before loading tables
        db.deleteExpiredBookings();

        tables = db.loadTables();

        System.out.println("Loaded " + tables.size() + " tables from database");
        for (TableItem table : tables) {
            System.out.println("Table: " + table.getName() + " - Booked: " + table.isBooked());
        }

        populateGrid();
    }

    //Make the datepicker only select today and the next 7 days.
    private void initializeDatePicker() {
        if (datePicker != null) {
            datePicker.setDayCellFactory(d -> new DateCell() {
                @Override
                public void updateItem(LocalDate item, boolean empty) {
                    super.updateItem(item, empty);
                    LocalDate today = LocalDate.now();
                    setDisable(empty || item.isBefore(today) || item.isAfter(today.plusDays(7)));
                }
            });
            datePicker.setValue(LocalDate.now());
            datePicker.valueProperty().addListener((obs, oldVal, newVal) -> refreshTableAvailability());
        }
    }

    //check phone number
    private void initializeCustomerFields() {
        if (phoneNumberField != null) {
            phoneNumberField.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.matches("\\d*")) {
                    phoneNumberField.setText(newValue.replaceAll("[^\\d]", ""));
                }
            });
        } else {
            System.err.println("Warning: phoneNumberField is not defined in FXML");
        }

        if (customerNameField == null) {
            System.err.println("Warning: customerNameField is not defined in FXML");
        }
    }

    //show pre and next button in image
    private void setupCarouselNavigation() {
        if (prevBtn != null) {
            prevBtn.setOnAction(e -> showPreviousCarouselImage());
        } else {
            System.err.println("Warning: prevBtn is not defined in FXML");
        }

        if (nextBtn != null) {
            nextBtn.setOnAction(e -> showNextCarouselImage());
        } else {
            System.err.println("Warning: nextBtn is not defined in FXML");
        }

        System.out.println("Carousel navigation setup completed");
    }

    //show image carousel
    private void initializeCarousel() {
        try {
            Image image1 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/couple1.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);
            Image image2 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/couple2.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);
            Image image3 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/familyTable1.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);
            Image image4 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/familyTable2.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);
            Image image5 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/familyTable3.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);
            Image image6 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/familyTable4.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);

            carouselImages.add(image1);
            carouselImages.add(image2);
            carouselImages.add(image3);
            carouselImages.add(image4);
            carouselImages.add(image5);
            carouselImages.add(image6);

            carouselImages.removeIf(image -> image.isError() || image.getWidth() <= 0);// remove image that has error

            if (carouselImages.isEmpty()) {
                createPlaceholderImages();
            } else {
                if (carouselImageView != null) {
                    carouselImageView.setImage(carouselImages.get(0));
                }
                createIndicators();
                setupAutoSlide();
            }
        } catch (Exception e) {
            System.out.println("Carousel images not found: " + e.getMessage());
            createPlaceholderImages();
        }
    }

    //If you select another item that is already selected, the previous items will be deleted
    private void deselectAllTableButtons() {
        if (tableGrid == null) return;

        for (Node node : tableGrid.getChildren()) {
            if (node instanceof VBox) {//find VBox instances
                VBox box = (VBox) node;
                for (Node child : box.getChildren()) {
                    if (child instanceof ToggleButton) {//find toggleButton
                        ToggleButton btn = (ToggleButton) child;
                        btn.setSelected(false);// deselect button
                    }
                }
            }
        }
    }

    //Creating a table in a button format and then creating a grid format
    private void populateGrid() {
        if (tableGrid == null) {
            System.err.println("Error: tableGrid is null");
            return;
        }

        tableGrid.getChildren().clear();
        System.out.println("Populating grid with " + tables.size() + " tables");

        if (tables.isEmpty()) {
            Label noTablesLabel = new Label("No tables available in database");
            noTablesLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
            tableGrid.add(noTablesLabel, 0, 0, 6, 1);
            return;
        }

        int col = 0, row = 0;
        int buttonsPerRow = 6; // 6 columns for 18 tables (3 rows)

        //all table create with btn style
        for (TableItem t : tables) {
            VBox box = new VBox(3);
            box.setAlignment(Pos.CENTER);

            ToggleButton btn = new ToggleButton(t.getName());//Create ToggleButton
            btn.setUserData(t);
            btn.setPrefWidth(70);
            btn.setPrefHeight(50);

            // Check both current bookings and time conflicts
            boolean isCurrentlyBooked = db.isTableBooked(t.getId());
            boolean hasTimeConflict = hasTimeConflict(t.getId());

            if (isCurrentlyBooked || hasTimeConflict) {
                btn.setDisable(true);//setDisable(true) - Makes the button unclickable
                btn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-font-size: 11px; -fx-background-radius: 6; -fx-opacity: 0.5;");
            } else {
                btn.setDisable(false);
                btn.setStyle("-fx-background-color: " + t.getColor() + "; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 6; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 2, 0, 0, 1);");
            }

            Label lbl = new Label(t.getType());
            lbl.setStyle("-fx-font-size: 9px; -fx-text-fill: #666; -fx-font-weight: bold;");
            lbl.setAlignment(Pos.CENTER);

            btn.setOnAction(ev -> {
                // Check if table is currently booked
                if (db.isTableBooked(t.getId())) {
                    showAlert("This table is currently booked! Please choose another table or different time.");
                    btn.setSelected(false);
                    return;
                }

                // Check for time conflicts with the selected time
                if (hasTimeConflict(t.getId())) {
                    showAlert("This table has conflicting bookings for the selected time!");
                    btn.setSelected(false);
                    return;
                }

                // If clicking the same table that's already selected, deselect it
                if (selected != null && selected.getId() == t.getId()) {
                    selected = null;
                    if (selectedTableLabel != null) {
                        selectedTableLabel.setText("No table selected");
                    }
                    btn.setSelected(false);
                } else {
                    // Deselect previously selected button
                    if (selected != null) {
                        deselectAllTableButtons();
                    }

                    // Select new table//If it is not null, it is added to the field.
                    selected = t;
                    if (selectedTableLabel != null) {
                        selectedTableLabel.setText(t.getName() + " (" + t.getType() + ")");
                    }
                    btn.setSelected(true);
                }
            });

            box.getChildren().addAll(btn, lbl);
            tableGrid.add(box, col, row);
            col++;
            if (col >= buttonsPerRow) {
                col = 0;
                row++;
            }
        }
    }

    //This is a method to check and update the Available/Unavailable status of tables.
    //Adding a table is an update to check if it is already in the booking.
    private void refreshTableAvailability() {
        if (tableGrid != null) {
            for (Node node : tableGrid.getChildren()) {
                if (node instanceof VBox) {
                    VBox box = (VBox) node;
                    for (Node child : box.getChildren()) {
                        if (child instanceof ToggleButton) {
                            ToggleButton btn = (ToggleButton) child;
                            TableItem table = (TableItem) btn.getUserData();//Let's find out which table this button is connected to.

                            // Check both current bookings and time conflicts
                            boolean isCurrentlyBooked = db.isTableBooked(table.getId());
                            boolean hasTimeConflict = hasTimeConflict(table.getId());

                            if (isCurrentlyBooked || hasTimeConflict) {
                                btn.setDisable(true);
                                btn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; " +
                                        "-fx-font-size: 11px; -fx-background-radius: 6; -fx-opacity: 0.5;");
                            } else {
                                btn.setDisable(false);
                                btn.setStyle("-fx-background-color: " + table.getColor() + "; -fx-text-fill: white; " +
                                        "-fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 6; " +
                                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 2, 0, 0, 1);");
                            }
                        }
                    }
                }
            }
        }
    }

    //Check start and end time repeatedly.
    private boolean hasTimeConflict(int tableId) {
        if (datePicker.getValue() == null) return false;

        LocalDate date = datePicker.getValue();
        int hour = hourSpinner.getValue();
        int durHours = hoursSpinner.getValue();

        LocalDateTime start = LocalDateTime.of(date, LocalTime.of(hour, 0));
        LocalDateTime end = start.plusHours(durHours);

        return db.hasOverlappingBooking(tableId, start, end);
    }

    //check data in fields and save booked information in database
    @FXML
    private void onBook() {
        // Validate customer information
        if (customerNameField == null || customerNameField.getText().trim().isEmpty()) {
            showAlert("Please enter customer name");
            if (customerNameField != null) customerNameField.requestFocus();
            return;
        }

        if (phoneNumberField == null || phoneNumberField.getText().trim().isEmpty()) {
            showAlert("Please enter phone number");
            if (phoneNumberField != null) phoneNumberField.requestFocus();
            return;
        }

        if (phoneNumberField.getText().trim().length() < 10) {
            showAlert("Please enter a valid phone number (at least 10 digits)");
            phoneNumberField.requestFocus();
            return;
        }

        //not selected table show error
        if (selected == null) {
            showAlert("Please select a table first");
            return;
        }

        //Booked start and end calculation
        LocalDate date = datePicker.getValue();
        int hour = hourSpinner.getValue();
        int durHours = hoursSpinner.getValue();

        LocalDateTime start = LocalDateTime.of(date, LocalTime.of(hour, 0));
        LocalDateTime end = start.plusHours(durHours);

        LocalDateTime now = LocalDateTime.now();

        // Allow booking for current time if it's today
        if (date.equals(LocalDate.now())) {
            if (start.isBefore(now.minusMinutes(30))) {
                showAlert("Cannot book for past time! Please select a future time.");
                return;
            }
        }

        if (hour < 9 || hour > 17) {
            showAlert("Start hour must be between 9 AM and 5 PM");
            return;
        }

        if (end.getHour() > 17 || (end.getHour() == 17 && end.getMinute() > 0)) {
            showAlert("Booking must end by 5:00 PM");
            return;
        }

        if (durHours > 3) {
            showAlert("Maximum booking duration is 3 hours");
            return;
        }

        // Check for time conflicts one more time before booking
        if (hasTimeConflict(selected.getId())) {
            showAlert("This table has conflicting bookings for the selected time! Please choose a different time.");
            return;
        }

        //store in database
        boolean ok = db.saveBookingWithCustomer(
                selected.getId(),
                start,
                end,
                customerNameField.getText().trim(),
                phoneNumberField.getText().trim()
        );

        if (!ok) {
            showAlert("Could not save booking. There might be an overlapping booking.");
            return;
        }

        showAlert("Successfully booked!\n" +
                "Table: " + selected.getName() + " (" + selected.getType() + ")\n" +
                "Time: " + formatDT(start) + " to " + formatDT(end) + "\n" +
                "Customer: " + customerNameField.getText() + "\n" +
                "Phone: " + phoneNumberField.getText());

        // Clear form and selection
        customerNameField.clear();
        phoneNumberField.clear();
        selected = null;
        if (selectedTableLabel != null) {
            selectedTableLabel.setText("No table selected");
        }

        // Clear table selection
        deselectAllTableButtons();

        // Refresh table availability
        refreshTableAvailability();
    }

    //date format
    private String formatDT(LocalDateTime dt) {
        return dt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a"));
    }

    //showAlert
    private void showAlert(String msg) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setHeaderText(null);
            a.setContentText(msg);
            a.showAndWait();
        });
    }

    //show next image if click next button
    @FXML
    public void showNextCarouselImage() {
        if (carouselImages.isEmpty()) return;
        currentCarouselIndex = (currentCarouselIndex + 1) % carouselImages.size();
        updateCarouselDisplay();
    }

    //show pre image
    @FXML
    public void showPreviousCarouselImage() {
        if (carouselImages.isEmpty()) return;
        currentCarouselIndex = (currentCarouselIndex - 1 + carouselImages.size()) % carouselImages.size();
        updateCarouselDisplay();
    }

    //Update all slides and everything related to the image.
    private void updateCarouselDisplay() {
        if (currentCarouselIndex >= 0 && currentCarouselIndex < carouselImages.size()) {
            if (carouselImageView != null) {
                carouselImageView.setImage(carouselImages.get(currentCarouselIndex));
            }
            updateIndicatorDisplay();
            if (carouselTimeline != null) {
                carouselTimeline.stop();
                carouselTimeline.play();
            }
        }
    }

    //The picture shows the balls.
    private void createIndicators() {
        if (indicatorBox == null) return;

        indicatorBox.getChildren().clear();
        for (int i = 0; i < carouselImages.size(); i++) {
            StackPane indicator = new StackPane();
            indicator.setPrefSize(14, 14);
            indicator.setStyle("-fx-background-radius: 7; -fx-background-color: " +
                    (i == currentCarouselIndex ? "#3498db" : "rgba(189, 195, 199, 0.6)") + ";");
            indicator.setCursor(javafx.scene.Cursor.HAND);

            final int index = i;
            indicator.setOnMouseClicked(e -> {
                currentCarouselIndex = index;
                updateCarouselDisplay();
            });
            indicatorBox.getChildren().add(indicator);
        }
    }

    //The ball changes color when it is updated.
    private void updateIndicatorDisplay() {
        if (indicatorBox == null) return;

        for (int i = 0; i < indicatorBox.getChildren().size(); i++) {
            StackPane indicator = (StackPane) indicatorBox.getChildren().get(i);
            indicator.setStyle("-fx-background-radius: 7; -fx-background-color: " +
                    (i == currentCarouselIndex ? "#3498db" : "rgba(189, 195, 199, 0.6)") + ";");
        }
    }

    //auto change  the image full 4 s
    private void setupAutoSlide() {
        carouselTimeline = new Timeline(new KeyFrame(Duration.seconds(4), e -> showNextCarouselImage()));
        carouselTimeline.setCycleCount(Timeline.INDEFINITE);
        carouselTimeline.play();
    }

    //If image has error show this
    private void createPlaceholderImages() {
        for (int i = 0; i < 4; i++) {
            javafx.scene.canvas.Canvas canvas = new javafx.scene.canvas.Canvas(IMAGE_WIDTH, IMAGE_HEIGHT);
            javafx.scene.canvas.GraphicsContext gc = canvas.getGraphicsContext2D();

            String[][] gradients = {
                    {"#667eea", "#764ba2"}, {"#f093fb", "#f5576c"},
                    {"#4facfe", "#00f2fe"}, {"#43e97b", "#38f9d7"}
            };

            javafx.scene.paint.LinearGradient gradient = new javafx.scene.paint.LinearGradient(
                    0, 0, 1, 0, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                    new javafx.scene.paint.Stop(0, javafx.scene.paint.Color.valueOf(gradients[i][0])),
                    new javafx.scene.paint.Stop(1, javafx.scene.paint.Color.valueOf(gradients[i][1]))
            );

            gc.setFill(gradient);
            gc.fillRect(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);
            gc.setFill(javafx.scene.paint.Color.WHITE);
            gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 28));
            gc.fillText("Restaurant View " + (i + 1), IMAGE_WIDTH/2 - 150, IMAGE_HEIGHT/2 - 10);
            gc.setFont(javafx.scene.text.Font.font("Arial", 16));
            gc.fillText("Beautiful dining experience", IMAGE_WIDTH/2 - 120, IMAGE_HEIGHT/2 + 20);

            javafx.scene.image.WritableImage wi = new javafx.scene.image.WritableImage((int)IMAGE_WIDTH, (int)IMAGE_HEIGHT);
            canvas.snapshot(null, wi);
            carouselImages.add(wi);
        }

        if (!carouselImages.isEmpty()) {
            if (carouselImageView != null) {
                carouselImageView.setImage(carouselImages.get(0));
            }
            createIndicators();
            setupAutoSlide();
        }
    }

    @FXML
    void goBack(ActionEvent event) throws IOException {
        if (db != null) {
            db.close();
        }
        Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml"));

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    @FXML
    private void viewBookings(ActionEvent event) throws IOException {
        if (db != null) {
            db.close();
        }
        Parent root = FXMLLoader.load(getClass().getResource("TableBooking/BookedInformation.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

}*/
package org.example.smoothieshop.TableBooking;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TableBookingController {

    @FXML private GridPane tableGrid;
    @FXML private Label selectedTableLabel;
    @FXML private DatePicker datePicker;
    @FXML private Spinner<Integer> hourSpinner;
    @FXML private Spinner<Integer> hoursSpinner;
    @FXML private Button bookButton;
    @FXML private TextField customerNameField;
    @FXML private TextField phoneNumberField;
    @FXML private ImageView carouselImageView;
    @FXML private HBox indicatorBox;
    @FXML private Button prevBtn;
    @FXML private Button nextBtn;
    @FXML private HBox phoneContainer;
    @FXML private Label validationLabel;

    private DatabaseHelper db;
    private List<TableItem> tables = new ArrayList<>();
    private TableItem selected = null;//Defines when the user clicks on a table.
    private List<Image> carouselImages = new ArrayList<>();
    private int currentCarouselIndex = 0;
    private Timeline carouselTimeline;// Automatically resize images
    private static final double IMAGE_WIDTH = 1339.0;
    private static final double IMAGE_HEIGHT = 270.0;

    @FXML
    public void initialize() {
        System.out.println("Initializing Test2 controller...");

        try {
            initializeCarousel();//show photo
            initializeSpinners();//check spinner number
            initializeDatabase();//Get the table from the database.
            initializeDatePicker();//datepicker choose today and next 7 day
            setupCarouselNavigation();//button pre and next for image
            initializeCustomerFields();//check phone number

            System.out.println("Test2 controller initialized successfully");
        } catch (Exception e) {
            System.err.println("Error during initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //spinner's value check(9am to 5 pm) 1 to 3
    private void initializeSpinners() {
        if (hourSpinner != null) {
            hourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(9, 17, 9));//min,max,start
            hourSpinner.valueProperty().addListener((obs, oldVal, newVal) -> refreshTableAvailability());//The refreshTableAvailability() method will be called every time the Spinner value changes.
        }
        if (hoursSpinner != null) {
            // Change max duration from 8 to 3 hours
            hoursSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 3, 2));
            hoursSpinner.valueProperty().addListener((obs, oldVal, newVal) -> refreshTableAvailability());
        }
    }

    //Get tables from the database
    private void initializeDatabase() {
        db = new DatabaseHelper();
        db.init();

        // Delete expired bookings before loading tables
        db.deleteExpiredBookings();

        tables = db.loadTables();

        System.out.println("Loaded " + tables.size() + " tables from database");
        for (TableItem table : tables) {
            System.out.println("Table: " + table.getName() + " - Booked: " + table.isBooked());
        }

        populateGrid();
    }

    //Make the datepicker only select today and the next 7 days.
    private void initializeDatePicker() {
        if (datePicker != null) {
            datePicker.setDayCellFactory(d -> new DateCell() {
                @Override
                public void updateItem(LocalDate item, boolean empty) {
                    super.updateItem(item, empty);
                    LocalDate today = LocalDate.now();
                    setDisable(empty || item.isBefore(today) || item.isAfter(today.plusDays(7)));
                }
            });
            datePicker.setValue(LocalDate.now());
            datePicker.valueProperty().addListener((obs, oldVal, newVal) -> refreshTableAvailability());
        }
    }

    //check phone number
    private void initializeCustomerFields() {
        // Initialize phone number field with Myanmar phone validation
        if (phoneNumberField != null) {
            // Phone number validation
            phoneNumberField.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.matches("\\d*")) {
                    phoneNumberField.setText(newValue.replaceAll("[^\\d]", ""));
                }

                // Limit to maximum 9 digits (Myanmar phone numbers are 7-9 digits after +95)
                if (newValue.length() > 9) {
                    phoneNumberField.setText(newValue.substring(0, 9));
                }

                // Validate Myanmar phone number
                validateMyanmarPhoneNumber(newValue);
            });

            // Add tooltip
            Tooltip phoneTooltip = new Tooltip("Enter 7 to 9 digits (e.g., 1234567)");
            phoneNumberField.setTooltip(phoneTooltip);
        }
    }

    private boolean validateMyanmarPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            if (validationLabel != null) {
                validationLabel.setText("");
                validationLabel.setVisible(false);
            }
            return false;
        }

        // Remove any non-digit characters
        String digitsOnly = phoneNumber.replaceAll("[^\\d]", "");

        // Check if it's 7 to 9 digits (without country code)
        boolean isValid = digitsOnly.matches("\\d{7,9}");

        if (validationLabel != null) {
            if (isValid) {
                validationLabel.setText("");
                validationLabel.setVisible(false);
            } else if (!digitsOnly.isEmpty()) {
                validationLabel.setText("Phone number must be 7 to 9 digits after +95");
                validationLabel.setVisible(true);
            } else {
                validationLabel.setText("");
                validationLabel.setVisible(false);
            }
        }

        return isValid;
    }

    //show pre and next button in image
    private void setupCarouselNavigation() {
        if (prevBtn != null) {
            prevBtn.setOnAction(e -> showPreviousCarouselImage());
        } else {
            System.err.println("Warning: prevBtn is not defined in FXML");
        }

        if (nextBtn != null) {
            nextBtn.setOnAction(e -> showNextCarouselImage());
        } else {
            System.err.println("Warning: nextBtn is not defined in FXML");
        }

        System.out.println("Carousel navigation setup completed");
    }

    //show image carousel
    private void initializeCarousel() {
        try {
            // Only load 4 specific images
            Image image1 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/couple1.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);
            Image image2 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/couple2.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);
            Image image3 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/familyTable1.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);
            Image image4 = new Image(getClass().getResourceAsStream("/org/example/smoothieshop/Images/familyTable2.jpg"),
                    IMAGE_WIDTH, IMAGE_HEIGHT, true, true);

            carouselImages.clear(); // Clear any existing images
            carouselImages.add(image1);
            carouselImages.add(image2);
            carouselImages.add(image3);
            carouselImages.add(image4);

            carouselImages.removeIf(image -> image.isError() || image.getWidth() <= 0);

            if (carouselImages.isEmpty()) {
                createPlaceholderImages();
            } else {
                if (carouselImageView != null) {
                    carouselImageView.setImage(carouselImages.get(0));
                }
                createIndicators();
                setupAutoSlide();
            }
        } catch (Exception e) {
            System.out.println("Carousel images not found: " + e.getMessage());
            createPlaceholderImages();
        }
    }
    //If you select another item that is already selected, the previous items will be deleted
    private void deselectAllTableButtons() {
        if (tableGrid == null) return;

        for (Node node : tableGrid.getChildren()) {
            if (node instanceof VBox) {//find VBox instances
                VBox box = (VBox) node;
                for (Node child : box.getChildren()) {
                    if (child instanceof ToggleButton) {//find toggleButton
                        ToggleButton btn = (ToggleButton) child;
                        btn.setSelected(false);// deselect button
                    }
                }
            }
        }
    }

    //Creating a table in a button format and then creating a grid format
    private void populateGrid() {
        if (tableGrid == null) {
            System.err.println("Error: tableGrid is null");
            return;
        }

        tableGrid.getChildren().clear();
        System.out.println("Populating grid with " + tables.size() + " tables");

        if (tables.isEmpty()) {
            Label noTablesLabel = new Label("No tables available in database");
            noTablesLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
            tableGrid.add(noTablesLabel, 0, 0, 6, 1);
            return;
        }

        int col = 0, row = 0;
        int buttonsPerRow = 6; // 6 columns for 18 tables (3 rows)

        //all table create with btn style
        for (TableItem t : tables) {
            VBox box = new VBox(3);
            box.setAlignment(Pos.CENTER);

            ToggleButton btn = new ToggleButton(t.getName());//Create ToggleButton
            btn.setUserData(t);
            btn.setPrefWidth(70);
            btn.setPrefHeight(50);

            // Check both current bookings and time conflicts
            boolean isCurrentlyBooked = db.isTableBooked(t.getId());
            boolean hasTimeConflict = hasTimeConflict(t.getId());

            if (isCurrentlyBooked || hasTimeConflict) {
                btn.setDisable(true);//setDisable(true) - Makes the button unclickable
                btn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; " +
                        "-fx-font-size: 11px; -fx-background-radius: 6; -fx-opacity: 0.5;");
            } else {
                btn.setDisable(false);
                btn.setStyle("-fx-background-color: " + t.getColor() + "; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 6; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 2, 0, 0, 1);");
            }

            Label lbl = new Label(t.getType());
            lbl.setStyle("-fx-font-size: 9px; -fx-text-fill: #666; -fx-font-weight: bold;");
            lbl.setAlignment(Pos.CENTER);

            btn.setOnAction(ev -> {
                // Check if table is currently booked
                if (db.isTableBooked(t.getId())) {
                    showAlert("This table is currently booked! Please choose another table or different time.");
                    btn.setSelected(false);
                    return;
                }

                // Check for time conflicts with the selected time
                if (hasTimeConflict(t.getId())) {
                    showAlert("This table has conflicting bookings for the selected time!");
                    btn.setSelected(false);
                    return;
                }

                // If clicking the same table that's already selected, deselect it
                if (selected != null && selected.getId() == t.getId()) {
                    selected = null;
                    if (selectedTableLabel != null) {
                        selectedTableLabel.setText("No table selected");
                    }
                    btn.setSelected(false);
                } else {
                    // Deselect previously selected button
                    if (selected != null) {
                        deselectAllTableButtons();
                    }

                    // Select new table//If it is not null, it is added to the field.
                    selected = t;
                    if (selectedTableLabel != null) {
                        selectedTableLabel.setText(t.getName() + " (" + t.getType() + ")");
                    }
                    btn.setSelected(true);
                }
            });

            box.getChildren().addAll(btn, lbl);
            tableGrid.add(box, col, row);
            col++;
            if (col >= buttonsPerRow) {
                col = 0;
                row++;
            }
        }
    }

    //This is a method to check and update the Available/Unavailable status of tables.
    //Adding a table is an update to check if it is already in the booking.
    private void refreshTableAvailability() {
        if (tableGrid != null) {
            for (Node node : tableGrid.getChildren()) {
                if (node instanceof VBox) {
                    VBox box = (VBox) node;
                    for (Node child : box.getChildren()) {
                        if (child instanceof ToggleButton) {
                            ToggleButton btn = (ToggleButton) child;
                            TableItem table = (TableItem) btn.getUserData();//Let's find out which table this button is connected to.

                            // Check both current bookings and time conflicts
                            boolean isCurrentlyBooked = db.isTableBooked(table.getId());
                            boolean hasTimeConflict = hasTimeConflict(table.getId());

                            if (isCurrentlyBooked || hasTimeConflict) {
                                btn.setDisable(true);
                                btn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-font-weight: bold; " +
                                        "-fx-font-size: 11px; -fx-background-radius: 6; -fx-opacity: 0.5;");
                            } else {
                                btn.setDisable(false);
                                btn.setStyle("-fx-background-color: " + table.getColor() + "; -fx-text-fill: white; " +
                                        "-fx-font-weight: bold; -fx-font-size: 11px; -fx-background-radius: 6; " +
                                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 2, 0, 0, 1);");
                            }
                        }
                    }
                }
            }
        }
    }

    //Check start and end time repeatedly.
    private boolean hasTimeConflict(int tableId) {
        if (datePicker.getValue() == null) return false;

        LocalDate date = datePicker.getValue();
        int hour = hourSpinner.getValue();
        int durHours = hoursSpinner.getValue();

        LocalDateTime start = LocalDateTime.of(date, LocalTime.of(hour, 0));
        LocalDateTime end = start.plusHours(durHours);

        return db.hasOverlappingBooking(tableId, start, end);
    }

    //check data in fields and save booked information in database
    @FXML
    private void onBook() {
        // Validate customer information
        if (customerNameField == null || customerNameField.getText().trim().isEmpty()) {
            showAlert("Please enter customer name");
            if (customerNameField != null) customerNameField.requestFocus();
            return;
        }

        if (phoneNumberField == null || phoneNumberField.getText().trim().isEmpty()) {
            showAlert("Please enter phone number");
            if (phoneNumberField != null) phoneNumberField.requestFocus();
            return;
        }

        // Validate Myanmar phone number (7-9 digits)
        String phoneNumber = phoneNumberField.getText().trim();
        if (!validateMyanmarPhoneNumber(phoneNumber)) {
            showAlert("Please enter a valid Myanmar phone number (7-9 digits)");
            phoneNumberField.requestFocus();
            return;
        }

        //not selected table show error
        if (selected == null) {
            showAlert("Please select a table first");
            return;
        }

        //Booked start and end calculation
        LocalDate date = datePicker.getValue();
        int hour = hourSpinner.getValue();
        int durHours = hoursSpinner.getValue();

        LocalDateTime start = LocalDateTime.of(date, LocalTime.of(hour, 0));
        LocalDateTime end = start.plusHours(durHours);

        LocalDateTime now = LocalDateTime.now();

        // Allow booking for current time if it's today
        if (date.equals(LocalDate.now())) {
            if (start.isBefore(now.minusMinutes(30))) {
                showAlert("Cannot book for past time! Please select a future time.");
                return;
            }
        }

        if (hour < 9 || hour > 17) {
            showAlert("Start hour must be between 9 AM and 5 PM");
            return;
        }

        if (end.getHour() > 17 || (end.getHour() == 17 && end.getMinute() > 0)) {
            showAlert("Booking must end by 5:00 PM");
            return;
        }

        if (durHours > 3) {
            showAlert("Maximum booking duration is 3 hours");
            return;
        }

        // Check for time conflicts one more time before booking
        if (hasTimeConflict(selected.getId())) {
            showAlert("This table has conflicting bookings for the selected time! Please choose a different time.");
            return;
        }

        // Format phone number with country code for database
        String formattedPhoneNumber = "+95" + phoneNumber;

        //store in database
        boolean ok = db.saveBookingWithCustomer(
                selected.getId(),
                start,
                end,
                customerNameField.getText().trim(),
                formattedPhoneNumber
        );

        if (!ok) {
            showAlert("Could not save booking. There might be an overlapping booking.");
            return;
        }

        showAlert("Successfully booked!\n" +
                "Table: " + selected.getName() + " (" + selected.getType() + ")\n" +
                "Time: " + formatDT(start) + " to " + formatDT(end) + "\n" +
                "Customer: " + customerNameField.getText() + "\n" +
                "Phone: " + formattedPhoneNumber);

        // Clear form and selection
        customerNameField.clear();
        phoneNumberField.clear();
        selected = null;
        if (selectedTableLabel != null) {
            selectedTableLabel.setText("No table selected");
        }

        // Clear table selection
        deselectAllTableButtons();

        // Refresh table availability
        refreshTableAvailability();
    }

    //date format
    private String formatDT(LocalDateTime dt) {
        return dt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a"));
    }

    //showAlert
    private void showAlert(String msg) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.INFORMATION);
            a.setHeaderText(null);
            a.setContentText(msg);
            a.showAndWait();
        });
    }

    //show next image if click next button
    @FXML
    public void showNextCarouselImage() {
        if (carouselImages.isEmpty()) return;
        currentCarouselIndex = (currentCarouselIndex + 1) % carouselImages.size();
        updateCarouselDisplay();
    }

    //show pre image
    @FXML
    public void showPreviousCarouselImage() {
        if (carouselImages.isEmpty()) return;
        currentCarouselIndex = (currentCarouselIndex - 1 + carouselImages.size()) % carouselImages.size();
        updateCarouselDisplay();
    }

    //Update all slides and everything related to the image.
    private void updateCarouselDisplay() {
        if (currentCarouselIndex >= 0 && currentCarouselIndex < carouselImages.size()) {
            if (carouselImageView != null) {
                carouselImageView.setImage(carouselImages.get(currentCarouselIndex));
            }
            updateIndicatorDisplay();
            if (carouselTimeline != null) {
                carouselTimeline.stop();
                carouselTimeline.play();
            }
        }
    }

    //The picture shows the balls.
    private void createIndicators() {
        if (indicatorBox == null) return;

        indicatorBox.getChildren().clear();
        for (int i = 0; i < carouselImages.size(); i++) {
            StackPane indicator = new StackPane();
            indicator.setPrefSize(14, 14);
            indicator.setStyle("-fx-background-radius: 7; -fx-background-color: " +
                    (i == currentCarouselIndex ? "#3498db" : "rgba(189, 195, 199, 0.6)") + ";");
            indicator.setCursor(javafx.scene.Cursor.HAND);

            final int index = i;
            indicator.setOnMouseClicked(e -> {
                currentCarouselIndex = index;
                updateCarouselDisplay();
            });
            indicatorBox.getChildren().add(indicator);
        }
    }

    //The ball changes color when it is updated.
    private void updateIndicatorDisplay() {
        if (indicatorBox == null) return;

        for (int i = 0; i < indicatorBox.getChildren().size(); i++) {
            StackPane indicator = (StackPane) indicatorBox.getChildren().get(i);
            indicator.setStyle("-fx-background-radius: 7; -fx-background-color: " +
                    (i == currentCarouselIndex ? "#3498db" : "rgba(189, 195, 199, 0.6)") + ";");
        }
    }

    //auto change  the image full 4 s
    private void setupAutoSlide() {
        carouselTimeline = new Timeline(new KeyFrame(Duration.seconds(4), e -> showNextCarouselImage()));
        carouselTimeline.setCycleCount(Timeline.INDEFINITE);
        carouselTimeline.play();
    }

    //If image has error show this
    private void createPlaceholderImages() {
        for (int i = 0; i < 4; i++) {
            javafx.scene.canvas.Canvas canvas = new javafx.scene.canvas.Canvas(IMAGE_WIDTH, IMAGE_HEIGHT);
            javafx.scene.canvas.GraphicsContext gc = canvas.getGraphicsContext2D();

            String[][] gradients = {
                    {"#667eea", "#764ba2"}, {"#f093fb", "#f5576c"},
                    {"#4facfe", "#00f2fe"}, {"#43e97b", "#38f9d7"}
            };

            javafx.scene.paint.LinearGradient gradient = new javafx.scene.paint.LinearGradient(
                    0, 0, 1, 0, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                    new javafx.scene.paint.Stop(0, javafx.scene.paint.Color.valueOf(gradients[i][0])),
                    new javafx.scene.paint.Stop(1, javafx.scene.paint.Color.valueOf(gradients[i][1]))
            );

            gc.setFill(gradient);
            gc.fillRect(0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);
            gc.setFill(javafx.scene.paint.Color.WHITE);
            gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 28));
            gc.fillText("Restaurant View " + (i + 1), IMAGE_WIDTH/2 - 150, IMAGE_HEIGHT/2 - 10);
            gc.setFont(javafx.scene.text.Font.font("Arial", 16));
            gc.fillText("Beautiful dining experience", IMAGE_WIDTH/2 - 120, IMAGE_HEIGHT/2 + 20);

            javafx.scene.image.WritableImage wi = new javafx.scene.image.WritableImage((int)IMAGE_WIDTH, (int)IMAGE_HEIGHT);
            canvas.snapshot(null, wi);
            carouselImages.add(wi);
        }

        if (!carouselImages.isEmpty()) {
            if (carouselImageView != null) {
                carouselImageView.setImage(carouselImages.get(0));
            }
            createIndicators();
            setupAutoSlide();
        }
    }

    @FXML
    void goBack(ActionEvent event) throws IOException {
        if (db != null) {
            db.close();
        }
        Parent root = FXMLLoader.load(getClass().getResource("/org/example/smoothieshop/HomePage/HomePage.fxml"));

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }

    @FXML
    private void viewBookings(ActionEvent event) throws IOException {
        if (db != null) {
            db.close();
        }
        Parent root = FXMLLoader.load(getClass().getResource("TableBooking/BookedInformation.fxml"));
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
}