package org.example.smoothieshop.Dashboard;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import org.example.smoothieshop.utils.DatabaseUtil;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label totalOrdersLabel;
    @FXML private Label totalEmployeesLabel;
    @FXML private Label totalRevenueLabel;
    @FXML private Label totalItemsLabel;
    @FXML private BarChart<String, Number> revenueChart;//string=x show ,numer=y show
    @FXML private CategoryAxis xAxis;//xAxis မှာ category show
    @FXML private NumberAxis yAxis;//yAxis မှာ  Number show

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupChart();
        loadDashboardData();
    }

    private void setupChart() {

        // Configure chart appearance
        revenueChart.setTitle("Daily Revenue (Last 7 Days)");
        revenueChart.setLegendVisible(false);//not show legend(eg * is apple)
        xAxis.setLabel("Date");
        yAxis.setLabel("Revenue");
        // Style the chart
        revenueChart.setStyle("-fx-background-color: white; -fx-padding: 10;");
    }

    private void loadDashboardData() {
        try {
            Connection conn = DatabaseUtil.getConnection();

            // Load total orders
            int totalOrders = getTotalOrders(conn);
            totalOrdersLabel.setText(String.valueOf(totalOrders));

            // Load total employees
            int totalEmployees = getTotalEmployees(conn);
            totalEmployeesLabel.setText(String.valueOf(totalEmployees));

            // Load total revenue
            double totalRevenue = getTotalRevenue(conn);
            totalRevenueLabel.setText(String.format("%,.0f", totalRevenue));

            // Load total items
            int totalItems = getTotalItems(conn);
            totalItemsLabel.setText(String.valueOf(totalItems));

            // Load chart data
            loadRevenueChartData(conn);

            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Database Error: " + e.getMessage());
        }
    }


    private void loadRevenueChartData(Connection conn) throws SQLException {
        // Get revenue data for last 7 days
        String sql = "SELECT DATE(order_date) as order_day, SUM(total_amount) as daily_revenue " +//get date  and get total mount from order_detail
                "FROM order_detail " +
                "WHERE order_date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +//only data get (curdate is today and get interval(7 days back))
                "GROUP BY DATE(order_date) " +//All orders on the same date will be grouped together.
                "ORDER BY order_day ASC";//Ascending

        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);

        //Chart Data store Series Object
        XYChart.Series<String, Number> series = new XYChart.Series<>();//,string=x axis,numer=y axis//series=stores data with group
        series.setName("Daily Revenue");

        // If no data found, show empty chart with last 7 days//
        if (!rs.isBeforeFirst()) {//no data
            showLast7DaysEmpty(series);
        } else {//has data
            // Create a map of existing data
            ObservableList<XYChart.Data<String, Number>> chartData = FXCollections.observableArrayList();//Chart data, store, xy list create

            while (rs.next()) {
                Date orderDate = rs.getDate("order_day");
                double dailyRevenue = rs.getDouble("daily_revenue");

                String formattedDate = formatDate(orderDate);
                chartData.add(new XYChart.Data<>(formattedDate, dailyRevenue));
            }

            series.getData().addAll(chartData);//Add all the data in the list to the series.
        }

        revenueChart.getData().clear();//Clearing existing data in the chart
        revenueChart.getData().add(series);//The newly prepared series is added to the chart and displayed.

        // Style the bars
        //Data<String, Number>("Jan 17", 180000)
        for (XYChart.Data<String, Number> data : series.getData()) {
            data.nodeProperty().addListener((observable, oldValue, newValue) -> {//nodeProperty() - Refers to the shape (bar, line, dot) of each data point // What property does the observable change?
                if (newValue != null) {
                    newValue.setStyle("-fx-bar-fill: #4CAF50; -fx-background-radius: 5;");
                }
            });
        }
    }

    //Loop through each data in the series
    //Example: If there are 3 data in the series, loop 3 times
    private void showLast7DaysEmpty(XYChart.Series<String, Number> series) {
        // Show last 7 days even if no data
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String formattedDate = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            series.getData().add(new XYChart.Data<>(formattedDate, 0));
        }
    }

    private String formatDate(Date date) {
        // Format date as "MM-dd" for better readability
        LocalDate localDate = date.toLocalDate();
        return localDate.format(DateTimeFormatter.ofPattern("MM-dd"));
    }

    private int getTotalOrders(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM order_detail";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        return rs.next() ? rs.getInt("total") : 0;
    }

    private int getTotalEmployees(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM employee";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        return rs.next() ? rs.getInt("total") : 0;
    }

    private double getTotalRevenue(Connection conn) throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_amount), 0) as total FROM order_detail";//sum total_amount if no data return 0
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        return rs.next() ? rs.getDouble("total") : 0;
    }

    private int getTotalItems(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) as total FROM item";
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        return rs.next() ? rs.getInt("total") : 0;
    }

    @FXML
    private void refreshDashboard() {
        loadDashboardData();
    }

    private void showError(String message) {
        System.err.println(message);
    }
}