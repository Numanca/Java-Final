package finalexam;

import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;
import java.util.regex.Pattern;

public class FinalExamApp extends Application {

    // DB config
    private static final String DB_URL = "jdbc:mysql://localhost:3307/final?useTimezone=true&serverTimezone=UTC";
    private static final String DB_USER = "root"; 
    private static final String DB_PASS = "Class123";

    private TextField txtFullName, txtAddress, txtContact, txtEmail, txtDesiredPosition, txtDesiredSalary, txtRelativesExplain;
    private DatePicker dpDateAvailable;
    private ComboBox<String> cbEducation;
    private ToggleGroup tgWorkAuthorization, tgRelativesWorking, tgGender;
    
    private final Pattern namePattern = Pattern.compile("^[A-Za-z ]{1,50}$");
    private final Pattern addressPattern = Pattern.compile("^[A-Za-z0-9 ,.-]{1,100}$");
    private final Pattern contactPattern = Pattern.compile("^\\d{10}$");
    private final Pattern emailPattern = Pattern.compile("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$");
    private final Pattern salaryPattern = Pattern.compile("^\\d{1,8}(\\.\\d{2})?$");

    @Override
    public void start(Stage stage) {
        stage.setTitle("John Company Employment Application");

        // Main container with border
        BorderPane mainPane = new BorderPane();
        mainPane.setStyle("-fx-border-color: #2a56c6; -fx-border-width: 2px; -fx-padding: 10px;");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(18));
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setAlignment(Pos.TOP_CENTER);

        // Create header with logo 
        
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        // Load company logo

     ImageView logo = new ImageView();
     try {
         Image companyLogo = new Image("file:company.jpg");
         logo.setImage(companyLogo);
         logo.setFitHeight(100); 
         logo.setFitWidth(150); 
         
         logo.setPreserveRatio(true);
         logo.setSmooth(true);  
     } catch (Exception e) {
         System.out.println("Could not load company logo: " + e.getMessage());
         // Create placeholder 
         logo.setFitHeight(80);
         logo.setStyle("-fx-background-color: lightgray;");
     }
        // Create header label
        Label title = new Label("Employment Application");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);
        
        // Create header background
        StackPane headerBackground = new StackPane();
        headerBackground.setStyle("-fx-background-color: #2a56c6; -fx-padding: 10px;");
        headerBackground.getChildren().add(title);
        HBox.setHgrow(headerBackground, Priority.ALWAYS);
        
        headerBox.getChildren().addAll(logo, headerBackground);
        mainPane.setTop(headerBox);

        // Section: Personal Information
        Label personalInfoLabel = createSectionLabel("Personal Information", false);
        GridPane.setColumnSpan(personalInfoLabel, 1);
        grid.add(personalInfoLabel, 0, 0);

        // Full Name 
        grid.add(new Label("Full Name:"), 0, 1);
        txtFullName = new TextField();
        txtFullName.setPromptText("Enter your full name");
        txtFullName.setPrefWidth(400); 
        GridPane.setColumnSpan(txtFullName, 2);
        grid.add(txtFullName, 1, 1);

        // Current Address 
        grid.add(new Label("Current Address:"), 0, 2);
        txtAddress = new TextField();
        txtAddress.setPromptText("Enter your current address");
        txtAddress.setPrefWidth(400); 
        GridPane.setColumnSpan(txtAddress, 2);
        grid.add(txtAddress, 1, 2);

        // Contact Number and Email 
        HBox contactEmailBox = new HBox(10);
        VBox contactBox = new VBox(5);
        contactBox.getChildren().add(new Label("Contact Number:"));
        txtContact = new TextField();
        txtContact.setPromptText("10 digits (no spaces)");
        contactBox.getChildren().add(txtContact);
        
        VBox emailBox = new VBox(5);
        emailBox.getChildren().add(new Label("Email Address:"));
        txtEmail = new TextField();
        txtEmail.setPromptText("Enter your email address");
        emailBox.getChildren().add(txtEmail);
        
        contactEmailBox.getChildren().addAll(contactBox, emailBox);
        GridPane.setColumnSpan(contactEmailBox, 2);
        grid.add(contactEmailBox, 0, 3);

        // Education and Gender
        HBox educationGenderBox = new HBox(10);
        VBox educationBox = new VBox(5);
        educationBox.getChildren().add(new Label("Highest Education:"));
        cbEducation = new ComboBox<>();
        cbEducation.getItems().addAll("High School", "Associate Degree", "Bachelor's Degree", "Master's Degree", "Doctorate");
        cbEducation.setPromptText("Select");
        educationBox.getChildren().add(cbEducation);
        
        VBox genderBox = new VBox(5);
        genderBox.getChildren().add(new Label("Gender:"));
        tgGender = new ToggleGroup();
        HBox genderOptions = new HBox(10);
        RadioButton rbMale = new RadioButton("Male");
        rbMale.setToggleGroup(tgGender);
        RadioButton rbFemale = new RadioButton("Female");
        rbFemale.setToggleGroup(tgGender);
        RadioButton rbOther = new RadioButton("Other");
        rbOther.setToggleGroup(tgGender);
        genderOptions.getChildren().addAll(rbMale, rbFemale, rbOther);
        genderBox.getChildren().add(genderOptions);
        
        educationGenderBox.getChildren().addAll(educationBox, genderBox);
        GridPane.setColumnSpan(educationGenderBox, 2);
        grid.add(educationGenderBox, 0, 4);

        // Section: Employment Eligibility
        Label employmentLabel = createSectionLabel("Employment Eligibility", false);
        GridPane.setColumnSpan(employmentLabel, 2);
        grid.add(employmentLabel, 0, 5);

        // Date Available and Desired Position 
        HBox datePositionBox = new HBox(10);
        VBox dateBox = new VBox(5);
        dateBox.getChildren().add(new Label("Date Available:"));
        dpDateAvailable = new DatePicker();
        dpDateAvailable.setPromptText("mm/dd/yyyy");
        dateBox.getChildren().add(dpDateAvailable);
        
        VBox positionBox = new VBox(5);
        positionBox.getChildren().add(new Label("Desired Position:"));
        txtDesiredPosition = new TextField();
        txtDesiredPosition.setPromptText("Enter desired position");
        positionBox.getChildren().add(txtDesiredPosition);
        
        datePositionBox.getChildren().addAll(dateBox, positionBox);
        GridPane.setColumnSpan(datePositionBox, 2);
        grid.add(datePositionBox, 0, 6);

        // Desired Salary 
        grid.add(new Label("Desired Salary:"), 0, 7);
        txtDesiredSalary = new TextField();
        txtDesiredSalary.setPromptText("Enter desired salary");
        txtDesiredSalary.setPrefWidth(400); 
        GridPane.setColumnSpan(txtDesiredSalary, 2);
        grid.add(txtDesiredSalary, 1, 7);

        // Work Authorization
        grid.add(new Label("Are you legally authorized to work in the country?"), 0, 8);
        tgWorkAuthorization = new ToggleGroup();
        HBox workAuthBox = new HBox(10);
        RadioButton rbYesAuth = new RadioButton("Yes");
        rbYesAuth.setToggleGroup(tgWorkAuthorization);
        RadioButton rbNoAuth = new RadioButton("No");
        rbNoAuth.setToggleGroup(tgWorkAuthorization);
        workAuthBox.getChildren().addAll(rbYesAuth, rbNoAuth);
        grid.add(workAuthBox, 1, 8);

        // Relatives 
        grid.add(new Label("Do you have relatives working for our company?"), 0, 9);
        tgRelativesWorking = new ToggleGroup();
        HBox relativesBox = new HBox(10);
        RadioButton rbYesRelatives = new RadioButton("Yes");
        rbYesRelatives.setToggleGroup(tgRelativesWorking);
        RadioButton rbNoRelatives = new RadioButton("No");
        rbNoRelatives.setToggleGroup(tgRelativesWorking);
        rbNoRelatives.setSelected(true); // Default to No
        relativesBox.getChildren().addAll(rbYesRelatives, rbNoRelatives);
        grid.add(relativesBox, 1, 9);

        // Relatives Explanation (initially disabled)
        grid.add(new Label("If yes, please explain further:"), 0, 10);
        txtRelativesExplain = new TextField();
        txtRelativesExplain.setPromptText("");
        txtRelativesExplain.setDisable(true);
        GridPane.setColumnSpan(txtRelativesExplain, 2);
        grid.add(txtRelativesExplain, 1, 10);

        // Add listener to enable/disable relatives explanation
        tgRelativesWorking.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == rbYesRelatives) {
                txtRelativesExplain.setDisable(false);
            } else {
                txtRelativesExplain.setDisable(true);
                txtRelativesExplain.clear();
            }
        });

        // Add separator line
        Separator separator = new Separator();
        separator.setPadding(new Insets(10, 0, 10, 0));
        GridPane.setColumnSpan(separator, 3);
        grid.add(separator, 0, 11);

        // Declaration and submit button 
        HBox bottomBox = new HBox(20);
        bottomBox.setAlignment(Pos.CENTER_LEFT);
        
        Label declaration = new Label("By submitting this application, you agree to adhere to company policies\nand provide accurate information throughout the employment process.");
        declaration.setWrapText(true);
        declaration.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        
        Button btnSubmit = new Button("Submit");
        btnSubmit.setStyle("-fx-font-weight: bold;");
        
        bottomBox.getChildren().addAll(declaration, btnSubmit);
        GridPane.setColumnSpan(bottomBox, 2);
        grid.add(bottomBox, 0, 12);

        // Message label
        Label lblMsg = new Label();
        lblMsg.setWrapText(true);
        GridPane.setColumnSpan(lblMsg, 2);
        grid.add(lblMsg, 0, 13);

        btnSubmit.setOnAction(e -> {
            String fullName = txtFullName.getText().trim();
            String address = txtAddress.getText().trim();
            String contact = txtContact.getText().trim();
            String email = txtEmail.getText().trim();
            String education = cbEducation.getValue();
            RadioButton selectedGender = (RadioButton) tgGender.getSelectedToggle();
            String gender = selectedGender != null ? selectedGender.getText() : "";
            LocalDate dateAvailable = dpDateAvailable.getValue();
            String desiredPosition = txtDesiredPosition.getText().trim();
            String desiredSalary = txtDesiredSalary.getText().trim();
            RadioButton selectedAuth = (RadioButton) tgWorkAuthorization.getSelectedToggle();
            String workAuthorization = selectedAuth != null ? selectedAuth.getText() : "";
            RadioButton selectedRelatives = (RadioButton) tgRelativesWorking.getSelectedToggle();
            String hasRelatives = selectedRelatives != null ? selectedRelatives.getText() : "";
            String relativesExplain = txtRelativesExplain.getText().trim();

            String validationError = validateAll(fullName, address, contact, email, education, gender, 
                                              dateAvailable, desiredPosition, desiredSalary, 
                                              workAuthorization, hasRelatives, relativesExplain);
            if (validationError != null) {
                lblMsg.setStyle("-fx-text-fill: red;");
                lblMsg.setText(validationError);
                return;
            }

            try {
                double salary = Double.parseDouble(desiredSalary);
                insertIntoDatabase(fullName, address, contact, email, education, gender,
                                dateAvailable, desiredPosition, salary, 
                                workAuthorization, hasRelatives, relativesExplain);
                
                lblMsg.setStyle("-fx-text-fill: green;");
                lblMsg.setText("Application submitted successfully!");
                clearForm();
            } catch (Exception ex) {
                lblMsg.setStyle("-fx-text-fill: red;");
                lblMsg.setText("Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        mainPane.setCenter(grid);
        Scene scene = new Scene(mainPane, 700, 800);
        stage.setScene(scene);
        stage.show();
    }

    // Helper method to create styled section labels
    private Label createSectionLabel(String text, boolean fullWidth) {
        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        label.setTextFill(Color.WHITE);
        label.setStyle("-fx-background-color: #2a56c6; -fx-padding: 5px;");
        label.setAlignment(Pos.CENTER_LEFT);
        
        if (fullWidth) {
            label.setMaxWidth(Double.MAX_VALUE);
        } else {
            label.setMaxWidth(Control.USE_PREF_SIZE);
        }
        return label;
    }

    private String validateAll(String fullName, String address, String contact, String email, 
                             String education, String gender, LocalDate dateAvailable, 
                             String desiredPosition, String desiredSalary, 
                             String workAuthorization, String hasRelatives, String relativesExplain) {
        
        if (fullName.isEmpty()) return "Full name is required.";
        if (!namePattern.matcher(fullName).matches()) return "Full name must be letters and spaces only (max 50).";
        if (address.isEmpty()) return "Current address is required.";
        if (!addressPattern.matcher(address).matches()) return "Address contains invalid characters.";
        if (contact.isEmpty()) return "Contact number is required.";
        if (!contactPattern.matcher(contact).matches()) return "Contact must be exactly 10 digits.";
        if (email.isEmpty()) return "Email address is required.";
        if (!emailPattern.matcher(email).matches()) return "Invalid email format.";
        if (education == null || education.isEmpty()) return "Highest educational attainment is required.";
        if (gender == null || gender.isEmpty()) return "Gender is required.";
        if (dateAvailable == null) return "Date available is required.";
        if (dateAvailable.isBefore(LocalDate.now())) return "Date available cannot be in the past.";
        if (desiredPosition.isEmpty()) return "Desired position is required.";
        if (desiredSalary.isEmpty()) return "Desired salary is required.";
        if (!salaryPattern.matcher(desiredSalary).matches()) return "Salary format incorrect. Use numbers with optional 2 decimal places.";
        if (workAuthorization.isEmpty()) return "Work authorization status is required.";
        if (hasRelatives.isEmpty()) return "Please indicate if you have relatives working for the company.";
        if (hasRelatives.equals("Yes") && relativesExplain.isEmpty()) return "Please explain about your relatives working for the company.";
        
        return null;
    }

    private void clearForm() {
        txtFullName.clear();
        txtAddress.clear();
        txtContact.clear();
        txtEmail.clear();
        cbEducation.getSelectionModel().clearSelection();
        tgGender.selectToggle(null);
        dpDateAvailable.setValue(null);
        txtDesiredPosition.clear();
        txtDesiredSalary.clear();
        tgWorkAuthorization.selectToggle(null);
        tgRelativesWorking.selectToggle(null);
        txtRelativesExplain.clear();
    }

    private void insertIntoDatabase(String fullName, String address, String contact, String email, 
            String education, String gender, LocalDate dateAvailable, 
            String desiredPosition, double desiredSalary, 
            String workAuthorization, String hasRelatives, 
            String relativesExplain) throws Exception {

Connection conn = null;
PreparedStatement psApplicant = null;
PreparedStatement psEmployment = null;
ResultSet rs = null;

try {
conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
System.out.println("Successfully connected to the database!");

// Insert into ApplicantTable
String sqlApplicant = "INSERT INTO ApplicantTable (full_name, current_address, contact_number, email, " +
          "education, gender) VALUES (?, ?, ?, ?, ?, ?)";

psApplicant = conn.prepareStatement(sqlApplicant, Statement.RETURN_GENERATED_KEYS);
psApplicant.setString(1, fullName);
psApplicant.setString(2, address);  
psApplicant.setString(3, contact);
psApplicant.setString(4, email);
psApplicant.setString(5, education);
psApplicant.setString(6, gender);
psApplicant.executeUpdate();

// Get generated applicant ID
rs = psApplicant.getGeneratedKeys();
int applicantId = -1;
if (rs.next()) {
applicantId = rs.getInt(1);
System.out.println("Inserted into ApplicantTable with ID: " + applicantId);
}

// Insert into EmploymentTable
String sqlEmployment = "INSERT INTO EmploymentTable (applicant_id, date_available, " +
           "desired_position, desired_salary, work_authorization, " +
           "has_relatives, relatives_explanation) " +
           "VALUES (?, ?, ?, ?, ?, ?, ?)";

psEmployment = conn.prepareStatement(sqlEmployment);
psEmployment.setInt(1, applicantId);
psEmployment.setDate(2, Date.valueOf(dateAvailable));
psEmployment.setString(3, desiredPosition);
psEmployment.setDouble(4, desiredSalary);
psEmployment.setString(5, workAuthorization);
psEmployment.setString(6, hasRelatives);
psEmployment.setString(7, relativesExplain);
psEmployment.executeUpdate();

System.out.println("Inserted into EmploymentTable successfully!");

} catch (Exception ex) {
System.err.println("Database operation failed: " + ex.getMessage());
throw ex;
} finally {
// Close resources
if (rs != null) rs.close();
if (psEmployment != null) psEmployment.close();
if (psApplicant != null) psApplicant.close();
if (conn != null) conn.close();
}
}

    public static void main(String[] args) {
        launch(args);
    }
}