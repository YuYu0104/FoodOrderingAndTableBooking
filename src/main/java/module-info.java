module org.example.smoothieshop {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires java.sql;





    // Needed so JavaFX can access controller classes via reflection
    opens org.example.smoothieshop to javafx.fxml;
    opens org.example.smoothieshop.HomePage to javafx.fxml;
    opens org.example.smoothieshop.Staff to javafx.fxml;
    opens org.example.smoothieshop.Menu to javafx.fxml;
    opens org.example.smoothieshop.Customer to javafx.fxml;
    opens org.example.smoothieshop.Dashboard to javafx.fxml;
    opens org.example.smoothieshop.Order to javafx.fxml;
    opens org.example.smoothieshop.TableBooking to javafx.fxml;
    opens org.example.smoothieshop.Admin.AdminFeatures to javafx.fxml;
    opens org.example.smoothieshop.Admin.Employee to javafx.fxml;
    opens org.example.smoothieshop.Admin.Item to javafx.fxml;
    opens org.example.smoothieshop.Manager to javafx.fxml;


    // If you want other modules to use your code
    exports org.example.smoothieshop;
    exports org.example.smoothieshop.HomePage;
    exports org.example.smoothieshop.Staff;
   exports  org.example.smoothieshop.Menu;
   exports org.example.smoothieshop.Manager;
   exports org.example.smoothieshop.Customer;
   exports org.example.smoothieshop.Dashboard;
    exports org.example.smoothieshop.Order;
    exports org.example.smoothieshop.TableBooking;
    exports org.example.smoothieshop.Admin.AdminFeatures;
    exports org.example.smoothieshop.Admin.Employee;
    exports org.example.smoothieshop.Admin.Item;

}
