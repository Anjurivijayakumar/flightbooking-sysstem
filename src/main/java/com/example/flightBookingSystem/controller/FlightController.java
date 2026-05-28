
package com.example.flightBookingSystem.controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.flightBookingSystem.model.Flight;

@Controller
public class FlightController {

    @Value("${spring.datasource.url}")
    private String dbUrl;
    @Value("${spring.datasource.username}")
    private String dbUsername;
    @Value("${spring.datasource.password}")
    private String dbPassword;

    /* 
     * TASK 1: Implement the getConnection() method to establish a connection to the database.
     * The method should return an object of Connection class.
     * Handle exceptions carefully.
     */  /*
     * This method establishes a connection to the database and returns the connection object.
     */
    private Connection getConnection() {
        Connection connection = null;
        try {
            connection = DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
            System.out.println("Connection established successfully");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
    
    /*
     * TASK 2: Implement the home() method to return 
     * the home page "index.html" with a list of all employees.
     * As part of this task, you need to implement getAllEmployees() method 
     * and call it in home() to get list of all employees.
     *
     * Note:
     * The index.html page already exists under resources/templates/ directory.
     * You need to pass the list of employees to the view using the model object.
     */
    @GetMapping("/")
    public String home(Model model) {
        List<Flight> flights = getAllFlights();
        model.addAttribute("flights", flights);
        return "index";
    }

    /*
     * This method returns a list of all employees from the database.
     */
    private List<Flight> getAllFlights() {
        // Implement this method to return a list of all employees from the database
        List<Flight> flights = new ArrayList<>();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * fROM flight1";
            PreparedStatement statement = conn.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();
            while(resultSet.next()) {
                Flight flight = new Flight();
                flight.setFlight_number(resultSet.getLong("flight_number"));
                flight.setSource(resultSet.getString("source"));
                flight.setDestination(resultSet.getString("destination"));
                flight.setDeparture_time(resultSet.getString("departure_time"));
                flight.setArrival_time(resultSet.getString("arrival_time"));
                flight.setPrice(resultSet.getDouble("price"));
                flights.add(flight);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return flights;
    }

    /*
     * TASK 3: Implement the feature to add a new employee.
     * As part of this task, you need to implement 2 methods:
     * 1. Implement showAddEmployeeForm() to display the add-employee form
     * 2. Implement addEmployee() to store the details of the employee in the database
     * 
     * Note: Write proper annotations for each of these methods
     */
    /*
     * This method returns the form to add a new employee.
     */
    @GetMapping("/add")
    public String showAddFlightForm(Model model) {
        model.addAttribute("flight", new Flight());
        return "add-flight";
    }


    /*
     * This method adds a new employee to the database.
     */
    @PostMapping("/add")
    public String addFlight(@ModelAttribute Flight flight, Model model) {
        try (Connection conn = getConnection()) {
            String timeStr = flight.getDeparture_time();
            Time sqlTime = Time.valueOf(timeStr + ":00");
             // Append ":00" to match "HH:mm:ss"
             String timest=flight.getArrival_time();
             Time sqlTime1=Time.valueOf(timest+":00");

            
            String sql = "INSERT INTO flight1 (flight_number,source, destination, departure_time,arrival_time, price) VALUES (?,?,?, ?, ?, ?)";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setLong(1, flight.getFlight_number());
            statement.setString(2, flight.getSource());
            statement.setString(3, flight.getDestination());
           statement.setTime(4, sqlTime); 
           statement.setTime(5,sqlTime1);
           //statement.setTime(3, timeStr);
            statement.setDouble(6, flight.getPrice());
            statement.executeUpdate();

            model.addAttribute("success", "Successfully added flight " + flight.getDestination());
            // Explicitly create new object to clear the form
            Flight newFlight = new Flight();
            model.addAttribute("flight", newFlight);
            return "add-flight";
        } catch (SQLException e) {
            model.addAttribute("error", "Error adding flight " + e.getMessage());
            e.printStackTrace();
            return "add-flight";
        }
    }
    // /*
    //  * TASK 4: Implement the feature to search employees by name. 
    //  * As part of this task, you need to implement searchEmployees() method.
    //  * The method should fetch the list of employees whose name contains 
    //  * the search keyword from the database and populate in index.html
    //  * 
    //  * Note: Write proper annotation for the method. 
    //  */
    //  /*
    //  * This method returns the list of employees whose name contains the search string.
    //  */
    @GetMapping("/search")
    public String searchFlights(@RequestParam String destination, Model model) {
        List<Flight> flights = new ArrayList<>();
        try (Connection conn = getConnection()) {
            String sql = "SELECT * FROM flight1 WHERE destination LIKE ?";
            PreparedStatement statement = conn.prepareStatement(sql);
            statement.setString(1, "%" + destination + "%");
            statement.executeQuery();
            ResultSet resultSet = statement.getResultSet();
            // Iterate over the result set and create a list of employees
            while (resultSet.next()) {
                Time time = resultSet.getTime("departure_time");
                LocalTime localTime = time.toLocalTime();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a"); // 02:30 PM
                String formattedTime = localTime.format(formatter);

                Flight flight = new Flight();
                flight.setFlight_number(resultSet.getLong("flight_number"));
                flight.setSource(resultSet.getString("source"));
                flight.setDestination(resultSet.getString("destination"));
                flight.setDeparture_time(formattedTime);
                flight.setArrival_time(formattedTime);
                flight.setPrice(resultSet.getDouble("price"));
                flights.add(flight);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        model.addAttribute("flights", flights);
        return "index";
    }


    /*
     * TASK 5: Implement the feature to edit an employee.
     * As part of this task, you need to implement 2 methods:
     * 1. Implement showEditForm() to display the edit-employee form
     * 2. Implement editEmployee() to update the details of the employee in the database
     * 
     */
    /*
     * This method returns the form to edit an employee with the given ID.
     */
    // @GetMapping("/edit/{flight_number}")
    // public String showEditForm(@PathVariable Long flight_number, Model model) {
    //     try {
    //         Flight flight = getFlightByFlight_number(flight_number);
    //         System.out.println("Flight num:" + flight.getFlight_number());
    //         System.out.println("Flight dest:" + flight.getDestination());
    //         model.addAttribute("flight", flight);
    //         return "edit-flight";
    //     } catch (Exception e) {
    //         model.addAttribute("error", e.getMessage());
    //         return "index";
    //     }
    // }

    @GetMapping("/edit/{flight_number}")
    public String showEditForm(@PathVariable Long flight_number, Model model) {
    try {
        Flight flight = getFlightByFlight_number(flight_number);
        model.addAttribute("flight", flight);
        return "edit-flight"; // Name of the JSP/HTML template
    } catch (Exception e) {
        model.addAttribute("error", e.getMessage());
        return "index"; // Redirect to index or error page
    }
}
private Flight getFlightByFlight_number(Long flight_number) throws Exception {
    Flight flight = new Flight();
    try (Connection conn = getConnection()) {
        String sql = "SELECT * FROM flight1 WHERE flight_number = ?";
        PreparedStatement statement = conn.prepareStatement(sql);
        statement.setLong(1, flight_number);
        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {
            flight.setFlight_number(resultSet.getLong("flight_number"));
            flight.setSource(resultSet.getString("source"));
            flight.setDestination(resultSet.getString("destination"));

            Time depTime = resultSet.getTime("departure_time");
            flight.setDeparture_time(depTime.toLocalTime().toString().substring(0,5)); // "HH:mm"

            Time arrTime = resultSet.getTime("arrival_time");
            flight.setArrival_time(arrTime.toLocalTime().toString().substring(0,5)); // "HH:mm"

            flight.setPrice(resultSet.getDouble("price"));
        } else {
            throw new Exception("Flight not found");
        }
    } catch (SQLException e) {
        e.printStackTrace();
        throw new Exception("Database error: " + e.getMessage());
    }
    return flight;
}



    /*
     * This method returns an employee with the given ID from the database.
     */
    /*
     * This method returns an employee with the given ID from the database.
     */
    // private Flight getFlightByFlight_number(Long flight_number) throws Exception {
    //     Flight flight = new Flight();
    //     try (Connection conn = getConnection()) {
            
    //         String sql = "SELECT * FROM flight1 WHERE flight_number = ?";
    //         PreparedStatement statement = conn.prepareStatement(sql);
    //         statement.setLong(1, flight_number);
    //         ResultSet resultSet = statement.executeQuery();
    //         // Time time = resultSet.getTime("departure_time");
    //         // LocalTime localTime = time.toLocalTime();
    //         // DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
    //         // String formattedTime = localTime.format(formatter);
    //        // flight.setDeparture_time(formattedTime); // ✅ safe

    //         if (resultSet.next()) {
    //             System.out.println("Flight number got from DB :" + resultSet.getLong("flight_number") );
    //             flight.setFlight_number(resultSet.getLong("flight_number"));
    //             flight.setDestination(resultSet.getString("destination"));
    //             // flight.setDeparture_time(formattedTime); // ✅ safe
    //             flight.setPrice(resultSet.getDouble("price"));
    //         } else {
    //             throw new Exception("Flight not found");
    //         }
    //     } catch (SQLException e) {
    //         e.printStackTrace();
    //     }
    //     return flight;
    // }
    @PostMapping("/edit/{flight_number}")
     public String editFlight(@PathVariable long flight_number, @ModelAttribute Flight flight, Model model) {
    try (Connection conn = getConnection()) {
        // Convert time strings to SQL Time format
        Time sqlDepartureTime = Time.valueOf(flight.getDeparture_time() + ":00");
        Time sqlArrivalTime = Time.valueOf(flight.getArrival_time() + ":00");

        String sql = "UPDATE flight1 SET source = ?, destination = ?, departure_time = ?, arrival_time = ?, price = ? WHERE flight_number = ?";
        PreparedStatement statement = conn.prepareStatement(sql);
        statement.setString(1, flight.getSource());
        statement.setString(2, flight.getDestination());
        statement.setTime(3, sqlDepartureTime);
        statement.setTime(4, sqlArrivalTime);
        statement.setDouble(5, flight.getPrice());
        statement.setLong(6, flight_number);

        statement.executeUpdate();

        model.addAttribute("success", "Successfully updated flight to " + flight.getDestination());
        model.addAttribute("flight", flight); // Show updated data in form
        return "edit-flight";
    } catch (SQLException e) {
        model.addAttribute("error", "Error updating flight: " + e.getMessage());
        e.printStackTrace();
        return "edit-flight";
    }
}


    // /*
    //  * This method updates an employee with the given ID in the database.
    //  */
    // @PostMapping("/edit/{flight_number}")
    // public String editFlight(@PathVariable long flight_number, @ModelAttribute Flight flight, Model model) {
    //     try (Connection conn = getConnection()) {
    //         String sql = "UPDATE flight1 SET source = ? , destination = ?, departure_time = ?, arrival_time = ?, price = ? WHERE flight_number = ?";
    //         PreparedStatement statement = conn.prepareStatement(sql);
    //         statement.setString(1, flight.getDestination());
    //         statement.setString(2, flight.getDeparture_time());
    //         statement.setDouble(3, flight.getPrice());
    //         statement.setLong(4, flight_number);
    //         statement.executeUpdate();

    //         model.addAttribute("success", "Successfully updated employee " + flight.getDestination());
    //         return "edit-flight";
    //     } catch (SQLException e) {
    //         model.addAttribute("error", "Error updating flight " + e.getMessage());
    //         e.printStackTrace();
    //         return "edit-flight";
    //     }
    // }

    // /*
    //  * TASK 6: Implement the feature to delete an employee.
    //  * As part of this task, you need to implement 2 methods:
    //  * 1. Implement showDeleteForm() to display the delete-employee form
    //  * 2. Implement deleteEmployee() to delete the employee from the database
    //  * 
    //  * Note: Write proper annotations for each of these methods
    //  */
    // /*
    //  * This method returns the form to delete an employee with the given ID.
    //  */
    @GetMapping("/delete/{flight_number}")
     public String showDeleteForm(@PathVariable Long flight_number, Model model) {
         try {
             Flight flight = getFlightByFlight_number(flight_number);
             model.addAttribute("flight", flight);
             return "delete-flight";
         } catch (Exception e) {
             model.addAttribute("error", e.getMessage());
             return "index";
         }
     }
    // /*
    //  * This method deletes an employee with the given ID from the database.
    //  */
     @PostMapping("/delete/{flight_number}")
     public String deleteFlight(@PathVariable Long flight_number, Model model, RedirectAttributes redirectAttributes) {
         try (Connection conn = getConnection()) {
             String sql = "DELETE from flight1 WHERE flight_number = ?";
             PreparedStatement statement = conn.prepareStatement(sql);
             statement.setLong(1, flight_number);
             statement.executeUpdate();
             redirectAttributes.addFlashAttribute("success", "Flight with Flight_number " + flight_number + " is successfully deleted!");

             return "redirect:/";
         } catch (SQLException e) {
             model.addAttribute("error", "Error deleting flight: " + e.getMessage());

             e.printStackTrace();
             return "index"; // or wherever you show flights

         }
     }
}