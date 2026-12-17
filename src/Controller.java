import java.util.List;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class Controller {

    @FXML private TextField budgetfield;
    @FXML private TextField ratefield;
    @FXML private ComboBox<String> usagecombo;
    @FXML private Button searchBtn;
    @FXML private Label statuslabel;
    @FXML private TableView<Laptop> laptoptable;
    @FXML private TableColumn<Laptop, String> namecol;
    @FXML private TableColumn<Laptop, Double> pricecol;
    @FXML private TableColumn<Laptop, String> CPUcol;
    @FXML private TableColumn<Laptop, String> RAMcol;
    @FXML private TableColumn<Laptop, String> storagecol;
    @FXML private TableColumn<Laptop, String> gpucol;
    @FXML private TableColumn<Laptop, String> screensizecol;

    public void initialize() {
        // ربط الأعمدة
        namecol.setCellValueFactory(new PropertyValueFactory<>("typeName"));
        pricecol.setCellValueFactory(new PropertyValueFactory<>("price"));
        CPUcol.setCellValueFactory(new PropertyValueFactory<>("cpu"));
        RAMcol.setCellValueFactory(new PropertyValueFactory<>("ram"));
        storagecol.setCellValueFactory(new PropertyValueFactory<>("memory"));
        gpucol.setCellValueFactory(new PropertyValueFactory<>("gpu"));
        screensizecol.setCellValueFactory(new PropertyValueFactory<>("inches"));
        pricecol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : String.format("%,.0f EGP", value));
            }
        });

        // ملء الاختيارات
        usagecombo.setItems(FXCollections.observableArrayList("Gaming", "Work", "Student"));
        usagecombo.setValue("Student");
        budgetfield.setPromptText("e.g. 80000");
        ratefield.setText(String.valueOf(Settings.usdToEgp()));
        laptoptable.setPlaceholder(new Label("Enter a budget and press the button."));
    }

    /** Reads a positive number, or shows a message and returns null. */
    private Double number(TextField field, String name) {
        try {
            double value = Double.parseDouble(field.getText().trim().replace(",", ""));
            if (value > 0 && !Double.isInfinite(value)) return value;
        } catch (NumberFormatException e) {
            // falls through to the message below
        }
        statuslabel.setText("Please write a number for the " + name + ".");
        return null;
    }

    @FXML
    public void handleSearch() {
        Double budget = number(budgetfield, "budget");
        if (budget == null) return;
        Double rate = number(ratefield, "dollar rate");
        if (rate == null) return;
        Settings.saveUsdToEgp(rate);
        String usage = usagecombo.getValue();

        // التحميل في الخلفية عشان الشاشة متهنجش
        Task<List<Laptop>> task = new Task<>() {
            @Override
            protected List<Laptop> call() throws Exception {
                return LaptopFinder.parse(LaptopFinder.download(), LaptopFinder.loadSpecs(), rate);
            }
        };
        task.setOnSucceeded(e -> {
            List<Laptop> found = LaptopFinder.choose(task.getValue(), budget, usage);
            laptoptable.setItems(FXCollections.observableArrayList(found));
            laptoptable.setPlaceholder(new Label("No laptops match."));
            statuslabel.setText(found.isEmpty()
                    ? "No " + usage + " laptops under this budget. Try a higher budget or another use."
                    : found.size() + " laptop(s) suit " + usage + " within your budget.");
            searchBtn.setDisable(false);
        });
        task.setOnFailed(e -> {
            statuslabel.setText("Could not load laptops. Check your internet connection and try again.");
            task.getException().printStackTrace();
            searchBtn.setDisable(false);
        });
        searchBtn.setDisable(true);
        statuslabel.setText("Searching...");
        Thread thread = new Thread(task, "laptop-search");
        thread.setDaemon(true);
        thread.start();
    }
}
