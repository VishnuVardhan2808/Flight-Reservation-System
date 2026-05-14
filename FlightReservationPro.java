import java.time.LocalDate;
import java.util.Random;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.Queue;
import java.util.LinkedList;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

/* ================= EXCEPTIONS ================= */

class SeatNotAvailableException extends Exception {
    public SeatNotAvailableException(String msg) { super(msg); }
}

class FlightNotFoundException extends Exception {
    public FlightNotFoundException(String msg) { super(msg); }
}

class InvalidLoginException extends Exception {
    public InvalidLoginException(String msg) { super(msg); }
}

/* ================= MODEL ================= */

abstract class Flight {
    private String id, source, destination, flightClass;
    private int totalSeats, availableSeats;
    protected double basePrice;
    private Queue<String> waitlist = new LinkedList<>();
    private String departureTime;
    private int durationHours;

    public Flight(String id, String src, String dest, int seats, double price, String fClass, String depTime, int durHours) {
        this.id=id; this.source=src; this.destination=dest; this.flightClass=fClass;
        this.totalSeats=seats; this.availableSeats=seats;
        this.basePrice=price;
        this.departureTime = depTime;
        this.durationHours = durHours;
    }

    public String getId(){ return id; }
    public String getSource(){ return source; }
    public String getDestination(){ return destination; }
    public String getFlightClass(){ return flightClass; }
    public int getAvailableSeats(){ return availableSeats; }
    public String getDepartureTime(){ return departureTime; }
    public int getDurationHours(){ return durationHours; }

    public String getArrivalTime(){
        String[] parts = departureTime.split(":");
        int hour = Integer.parseInt(parts[0]);
        int min = Integer.parseInt(parts[1]);
        hour = (hour + durationHours) % 24;
        return String.format("%02d:%02d", hour, min);
    }

    public double getDynamicPrice(){
        if(availableSeats < totalSeats*0.2) return calculatePrice()*1.5;
        return calculatePrice();
    }

    public void bookSeat(String user) throws SeatNotAvailableException{
        if(availableSeats<=0){
            waitlist.add(user);
            throw new SeatNotAvailableException("Flight Full → Added to Waitlist");
        }
        availableSeats--;
    }

    public String cancelSeat(){
        availableSeats++;
        return waitlist.poll();
    }

    public abstract double calculatePrice();
}

class EconomyFlight extends Flight{
    public EconomyFlight(String i,String s,String d,int seats,double price, String depTime, int durHours){
        super(i,s,d,seats,price,"Economy", depTime, durHours);
    }
    public double calculatePrice(){ return basePrice; }
}

class BusinessFlight extends Flight{
    public BusinessFlight(String i,String s,String d,int seats,double price, String depTime, int durHours){
        super(i,s,d,seats,price,"Business", depTime, durHours);
    }
    public double calculatePrice(){ return basePrice*1.5; }
}

class FirstClassFlight extends Flight{
    public FirstClassFlight(String i,String s,String d,int seats,double price, String depTime, int durHours){
        super(i,s,d,seats,price,"First Class", depTime, durHours);
    }
    public double calculatePrice(){ return basePrice*2.0; }
}

/* ================= USER ================= */

class User{
    private String u,p;
    public User(String u,String p){ this.u=u; this.p=p; }
    public String getUsername(){ return u; }
    public String getPassword(){ return p; }
}

/* ================= BOOKING ================= */

class Booking{
    private String pnr;
    private User user;
    private Flight flight;
    private String passengerName;
    private String passengerUsername;
    private int passengerAge;
    private String passengerGender;
    private String passengerClass;
    private String dateTime;
    private String seat;
    private String gate;
    private String boardingGroup;

    public Booking(User u, Flight f, String name, String uname, int age, String gender, String pClass, String dt, String s, String g, String bg){
        user=u; flight=f; passengerName=name; passengerUsername=uname; passengerAge=age; passengerGender=gender; passengerClass=pClass;
        dateTime=dt; seat=s; gate=g; boardingGroup=bg;
        pnr=UUID.randomUUID().toString().substring(0,8);
    }

    public String getPnr(){ return pnr; }
    public User getUser(){ return user; }
    public Flight getFlight(){ return flight; }
    public String getPassengerName(){ return passengerName; }
    public String getPassengerUsername(){ return passengerUsername; }
    public int getPassengerAge(){ return passengerAge; }
    public String getPassengerGender(){ return passengerGender; }
    public String getPassengerClass(){ return passengerClass; }
    public String getDateTime(){ return dateTime; }
    public String getSeat(){ return seat; }
    public String getGate(){ return gate; }
    public String getBoardingGroup(){ return boardingGroup; }
}

/* ================= SERVICE ================= */

class ReservationSystem{
    private List<Flight> flights=new ArrayList<>();
    private List<User> users=new ArrayList<>();
    private List<Booking> bookings=new ArrayList<>();

    public ReservationSystem(){
        // Domestic flights
        flights.add(new EconomyFlight("F101","Hyderabad","Delhi",5,5000,"08:00",3));
        flights.add(new BusinessFlight("F102","Chennai","Mumbai",3,8000,"10:30",2));
        flights.add(new FirstClassFlight("F103","Delhi","Mumbai",2,15000,"14:00",2));
        flights.add(new EconomyFlight("F104","Mumbai","Bangalore",6,4000,"16:45",2));
        flights.add(new BusinessFlight("F105","Bangalore","Hyderabad",4,7000,"09:15",1));
        flights.add(new FirstClassFlight("F106","Chennai","Delhi",1,20000,"12:00",4));
        flights.add(new EconomyFlight("F107","Delhi","Chennai",7,4500,"18:30",4));
        flights.add(new BusinessFlight("F108","Hyderabad","Bangalore",5,6500,"06:00",1));
        
        // International flights
        flights.add(new EconomyFlight("F201","Hyderabad","Dubai",5,25000,"22:00",4));
        flights.add(new BusinessFlight("F202","Delhi","Singapore",3,35000,"01:00",7));
        flights.add(new FirstClassFlight("F203","Mumbai","London",2,75000,"19:30",10));
        flights.add(new EconomyFlight("F204","Bangalore","New York",4,60000,"23:45",18));
        flights.add(new BusinessFlight("F205","Chennai","Tokyo",3,55000,"15:20",9));
        flights.add(new FirstClassFlight("F206","Delhi","Paris",1,80000,"20:15",8));
        flights.add(new EconomyFlight("F207","Mumbai","Sydney",6,65000,"11:00",12));
        flights.add(new BusinessFlight("F208","Hyderabad","Frankfurt",4,45000,"17:45",9));
        
        users.add(new User("User","1234"));
    }

    public User login(String u,String p) throws InvalidLoginException{
        for(User user:users)
            if(user.getUsername().equals(u)&&user.getPassword().equals(p))
                return user;
        throw new InvalidLoginException("Invalid Login");
    }

    public Booking book(User user,String flightId,String pname, String puname, int age, String gender, String passengerClass, String selectedDate, String selectedTime) throws Exception{
        Flight f=findFlight(flightId);
        f.bookSeat(user.getUsername());
        Random rand = new Random();
        String dateTime = selectedDate + " " + selectedTime;
        String seat = (char)('A' + rand.nextInt(6)) + "" + (rand.nextInt(30) + 1);
        String gate = "G" + (rand.nextInt(10) + 1);
        String boardingGroup = "" + (char)('A' + rand.nextInt(5));
        Booking b=new Booking(user,f,pname,puname,age,gender,passengerClass,dateTime,seat,gate,boardingGroup);
        bookings.add(b);
        return b;
    }

    public Flight findFlight(String id) throws FlightNotFoundException{
        for(Flight f:flights)
            if(f.getId().equals(id)) return f;
        throw new FlightNotFoundException("Flight Not Found");
    }

    public List<Flight> getFlights(){ return flights; }
    public List<Booking> getBookings(){ return bookings; }
}

/* ================= THEME ================= */

class Theme {
    static Color PRIMARY = new Color(25, 118, 210);  // Blue
    static Color SECONDARY = new Color(66, 165, 245); // Light Blue
    static Color BUTTON = new Color(33, 33, 33);     // Dark Gray
    static Color BACKGROUND = new Color(245, 245, 245); // Light Gray
    static Color TEXT = new Color(33, 33, 33);        // Dark Gray
}

/* ================= LOGIN SCREEN ================= */

class LoginFrame extends JFrame{
    public LoginFrame(ReservationSystem system){
        setTitle("✈️Flight Reservation Login");
        setSize(400,300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel header = new JPanel();
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        JLabel title = new JLabel("Flight Reservation System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Form Panel
        JPanel form = new JPanel(new GridLayout(4,2,10,10));
        form.setBorder(BorderFactory.createEmptyBorder(20,40,20,40));
        form.setBackground(Color.WHITE);

        JTextField user = new JTextField();
        user.setBorder(BorderFactory.createTitledBorder("Username"));
        JPasswordField pass = new JPasswordField();
        pass.setBorder(BorderFactory.createTitledBorder("Password"));
        JButton login = new JButton("Login");
        login.setBackground(Theme.BUTTON);
        login.setForeground(Color.black);
        login.setFont(new Font("Arial", Font.BOLD, 14));
        login.setFocusPainted(false);

        form.add(new JLabel("Username:"));
        form.add(user);
        form.add(new JLabel("Password:"));
        form.add(pass);
        form.add(new JLabel());
        form.add(login);

        add(form, BorderLayout.CENTER);

        login.addActionListener(e->{
            try{
                User u = system.login(user.getText(), new String(pass.getPassword()));
                new DashboardFrame(system,u).setVisible(true);
                dispose();
            }catch(Exception ex){
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

/* ================= DASHBOARD ================= */

class DashboardFrame extends JFrame{
    public DashboardFrame(ReservationSystem system,User user){
        setTitle("Dashboard - Flight Reservation");
        setSize(500,350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel();
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        JLabel welcome = new JLabel("Welcome, " + user.getUsername() + "!", SwingConstants.CENTER);
        welcome.setFont(new Font("Arial", Font.BOLD, 24));
        welcome.setForeground(Color.WHITE);
        header.add(welcome);
        add(header, BorderLayout.NORTH);

        // Center Panel
        JPanel center = new JPanel();
        center.setBackground(Color.WHITE);
        center.setBorder(BorderFactory.createEmptyBorder(30,30,30,30));
        center.setLayout(new GridLayout(2,1,10,10));

        JButton search = new JButton("Search & Book Flights");
        search.setBackground(Theme.BUTTON);
        search.setForeground(Color.black);
        search.setFont(new Font("Arial", Font.BOLD, 16));
        search.setFocusPainted(false);
        search.setPreferredSize(new Dimension(250, 50));

        JButton viewBookings = new JButton("View My Bookings");
        viewBookings.setBackground(Theme.SECONDARY);
        viewBookings.setForeground(Color.black);
        viewBookings.setFont(new Font("Arial", Font.BOLD, 16));
        viewBookings.setFocusPainted(false);
        viewBookings.setPreferredSize(new Dimension(250, 50));

        center.add(search);
        center.add(viewBookings);
        add(center, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel();
        footer.setBackground(Theme.PRIMARY);
        JLabel footerLabel = new JLabel("© 2026 Flight Reservation System", SwingConstants.CENTER);
        footerLabel.setForeground(Color.WHITE);
        footer.add(footerLabel);
        add(footer, BorderLayout.SOUTH);

        search.addActionListener(e->{
            new SearchFrame(system,user).setVisible(true);
            dispose();
        });

        viewBookings.addActionListener(e->{
            new BookingsFrame(system,user).setVisible(true);
            dispose();
        });
    }
}

/* ================= SEARCH + TABLE ================= */

class SearchFrame extends JFrame{
    public SearchFrame(ReservationSystem system,User user){
        setTitle("Search Flights");
        setSize(700,500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel();
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JLabel title = new JLabel("Available Flights", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Filter Panel
        JPanel filterPanel = new JPanel(new GridLayout(2,5,5,5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Search Filters"));
        filterPanel.setBackground(Color.WHITE);

        JComboBox<String> sourceFilter = new JComboBox<>(new String[]{"All", "Hyderabad", "Delhi", "Chennai", "Mumbai", "Bangalore", "Dubai", "Singapore", "London", "New York", "Tokyo", "Paris", "Sydney", "Frankfurt"});
        JComboBox<String> destFilter = new JComboBox<>(new String[]{"All", "Hyderabad", "Delhi", "Chennai", "Mumbai", "Bangalore", "Dubai", "Singapore", "London", "New York", "Tokyo", "Paris", "Sydney", "Frankfurt"});
        
        // Date selection
        JComboBox<String> dayFilter = new JComboBox<>();
        for(int i=1; i<=31; i++) dayFilter.addItem(String.valueOf(i));
        JComboBox<String> monthFilter = new JComboBox<>(new String[]{"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"});
        JComboBox<String> yearFilter = new JComboBox<>(new String[]{"2026"});
        
        JButton searchBtn = new JButton("Search");
        searchBtn.setBackground(Theme.SECONDARY);
        searchBtn.setForeground(Color.black);

        filterPanel.add(new JLabel("From:"));
        filterPanel.add(sourceFilter);
        filterPanel.add(new JLabel("To:"));
        filterPanel.add(destFilter);
        
        filterPanel.add(new JLabel("Day:"));
        filterPanel.add(dayFilter);
        filterPanel.add(new JLabel("Month:"));
        filterPanel.add(monthFilter);
        filterPanel.add(new JLabel("Year:"));
        filterPanel.add(yearFilter);
        filterPanel.add(searchBtn);

        add(filterPanel, BorderLayout.NORTH);

        // Table
        String[] cols = {"Flight ID", "Source", "Destination", "Date", "Dep Time", "Arr Time", "Duration", "Available Seats", "Price"};
        DefaultTableModel model = new DefaultTableModel(cols, 0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Flight List"));
        add(scroll, BorderLayout.CENTER);

        // Populate initial table
        populateTable(model, system.getFlights(), "Today");

        // Search action
        searchBtn.addActionListener(e -> {
            List<Flight> filtered = new ArrayList<>();
            String src = (String) sourceFilter.getSelectedItem();
            String dest = (String) destFilter.getSelectedItem();
            String day = (String) dayFilter.getSelectedItem();
            String month = (String) monthFilter.getSelectedItem();
            String year = (String) yearFilter.getSelectedItem();
            
            String selectedDate = day + " " + month + " " + year;

            for (Flight f : system.getFlights()) {
                boolean match = true;
                if (!"All".equals(src) && !f.getSource().equals(src)) match = false;
                if (!"All".equals(dest) && !f.getDestination().equals(dest)) match = false;
                if (match) filtered.add(f);
            }
            populateTable(model, filtered, selectedDate);
        });

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JButton book = new JButton("Book Selected Flight");
        book.setBackground(Theme.BUTTON);
        book.setForeground(Color.black);
        book.setFont(new Font("Arial", Font.BOLD, 14));
        book.setFocusPainted(false);

        JButton backToDashboard = new JButton("Back to Dashboard");
        backToDashboard.setBackground(Theme.SECONDARY);
        backToDashboard.setForeground(Color.black);
        backToDashboard.setFont(new Font("Arial", Font.BOLD, 14));
        backToDashboard.setFocusPainted(false);

        buttonPanel.add(book);
        buttonPanel.add(backToDashboard);
        add(buttonPanel, BorderLayout.SOUTH);

        book.addActionListener(e->{
            int row = table.getSelectedRow();
            if(row == -1){
                JOptionPane.showMessageDialog(this, "Please select a flight to book.", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String flightId = (String)model.getValueAt(row, 0);
            String selDate = (String) dayFilter.getSelectedItem() + " " + monthFilter.getSelectedItem() + " " + yearFilter.getSelectedItem();
            try {
                Flight f = system.findFlight(flightId);
                String selTime = f.getDepartureTime();
                new PassengerFrame(system, user, flightId, selDate, selTime).setVisible(true);
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        });

        backToDashboard.addActionListener(e->{
            new DashboardFrame(system,user).setVisible(true);
            dispose();
        });
    }

    private void populateTable(DefaultTableModel model, List<Flight> flights, String date) {
        model.setRowCount(0); // Clear table
        for (Flight f : flights) {
            model.addRow(new Object[]{
                    f.getId(), f.getSource(), f.getDestination(),
                    date, f.getDepartureTime(), f.getArrivalTime(), f.getDurationHours() + " hrs",
                    f.getAvailableSeats(), "₹" + (int) f.getDynamicPrice()
            });
        }
    }
}

/* ================= PASSENGER FORM ================= */

class PassengerFrame extends JFrame{
    private String selectedDate, selectedTime;
    
    public PassengerFrame(ReservationSystem system,User user,String flightId, String selDate, String selTime){
        this.selectedDate = selDate;
        this.selectedTime = selTime;
        setSize(450,400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel();
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JLabel title = new JLabel("Enter Passenger Details", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Form Panel
        JPanel form = new JPanel(new GridLayout(6,2,10,10));
        form.setBorder(BorderFactory.createEmptyBorder(20,40,20,40));
        form.setBackground(Color.WHITE);

        JTextField name = new JTextField();
        name.setBorder(BorderFactory.createTitledBorder("Full Name"));
        JTextField age = new JTextField();
        age.setBorder(BorderFactory.createTitledBorder("Age"));
        JComboBox<String> gender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        gender.setBorder(BorderFactory.createTitledBorder("Gender"));
        gender.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value != null) {
                    if (value.equals("Male")) {
                        setForeground(Color.BLUE);
                    } else if (value.equals("Female")) {
                        setForeground(Color.PINK);
                    } else if (value.equals("Other")) {
                        setForeground(Color.GREEN);
                    }
                }
                return this;
            }
        });
        JComboBox<String> passengerClass = new JComboBox<>(new String[]{"Economy", "Business", "First Class"});
        passengerClass.setBorder(BorderFactory.createTitledBorder("Class"));
        JButton book = new JButton("Confirm Booking");
        book.setBackground(Theme.BUTTON);
        book.setForeground(Color.black);
        book.setFont(new Font("Arial", Font.BOLD, 14));
        book.setFocusPainted(false);

        form.add(new JLabel("Name:"));
        form.add(name);
        form.add(new JLabel("Age:"));
        form.add(age);
        form.add(new JLabel("Gender:"));
        form.add(gender);
        form.add(new JLabel("Class:"));
        form.add(passengerClass);
        form.add(new JLabel());
        form.add(book);

        add(form, BorderLayout.CENTER);

        book.addActionListener(e->{
            try{
                int ageVal = Integer.parseInt(age.getText());
                String genderVal = (String)gender.getSelectedItem();
                String classVal = (String)passengerClass.getSelectedItem();
                Booking b = system.book(user, flightId, name.getText(), name.getText(), ageVal, genderVal, classVal, selectedDate, selectedTime);
                new TicketFrame(system, user, b).setVisible(true);
                dispose();
            }catch(NumberFormatException ex){
                JOptionPane.showMessageDialog(this, "Please enter a valid age.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }catch(Exception ex){
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

/* ================= TICKET ================= */

class TicketFrame extends JFrame{
    private ReservationSystem system;
    private User user;
    
    public TicketFrame(ReservationSystem system, User user, Booking b){
        this.system = system;
        this.user = user;
        setSize(900, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Main panel with drop shadow effect
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        mainPanel.setBackground(Color.WHITE);

        // Top red band
        JPanel topBand = new JPanel();
        topBand.setBackground(new Color(139, 0, 0)); // Deep red
        topBand.setPreferredSize(new Dimension(0, 40));
        JLabel titleLabel = new JLabel("AIR TICKET", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        topBand.add(titleLabel);
        mainPanel.add(topBand, BorderLayout.NORTH);

        // Bottom red band with barcode
        JPanel bottomBand = new JPanel(new BorderLayout());
        bottomBand.setBackground(new Color(139, 0, 0));
        bottomBand.setPreferredSize(new Dimension(0, 60));

        // Simple barcode representation
        JLabel barcode = new JLabel("||||| ||||| ||||| ||||| ||||| ||||| ||||| ||||| ||||| |||||");
        barcode.setFont(new Font("Monospaced", Font.BOLD, 20));
        barcode.setForeground(Color.WHITE);
        barcode.setHorizontalAlignment(SwingConstants.CENTER);
        bottomBand.add(barcode, BorderLayout.CENTER);

        mainPanel.add(bottomBand, BorderLayout.SOUTH);

        // Center content
        JPanel centerPanel = new JPanel(new BorderLayout());

        // Left section: BOARDING PASS
        JPanel leftPanel = new JPanel(null);
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setPreferredSize(new Dimension(300, 0));

        JLabel boardingLabel = new JLabel("BOARDING PASS");
        boardingLabel.setFont(new Font("Arial", Font.BOLD, 16));
        boardingLabel.setBounds(20, 20, 200, 20);

        JLabel passengerLabel = new JLabel("PASSENGER: " + b.getPassengerName());
        passengerLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        passengerLabel.setBounds(20, 50, 250, 15);

        JLabel passengerClassLabel = new JLabel("CLASS: " + b.getPassengerClass());
        passengerClassLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        passengerClassLabel.setBounds(20, 65, 250, 15);

        JLabel flightLabel = new JLabel("FLIGHT: " + b.getFlight().getId());
        flightLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        flightLabel.setBounds(20, 80, 250, 15);

        JLabel dateLabel = new JLabel("DEPARTURE: " + b.getDateTime());
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        dateLabel.setBounds(20, 95, 250, 15);

        JLabel arrivalLabel = new JLabel("ARRIVAL: " +  b.getFlight().getArrivalTime());
        arrivalLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        arrivalLabel.setBounds(20, 110, 250, 15);

        JLabel durationLabel = new JLabel("DURATION: " + b.getFlight().getDurationHours() + " hours");
        durationLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        durationLabel.setBounds(20, 125, 250, 15);

        JLabel seatLabel = new JLabel("SEAT: " + b.getSeat());
        seatLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        seatLabel.setBounds(20, 140, 250, 15);

        JLabel gateLabel = new JLabel("GATE: " + b.getGate());
        gateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gateLabel.setBounds(20, 155, 250, 15);

        // Large boarding group
        JLabel groupLabel = new JLabel(b.getBoardingGroup(), SwingConstants.CENTER);
        groupLabel.setFont(new Font("Arial", Font.BOLD, 48));
        groupLabel.setForeground(new Color(139, 0, 0));
        groupLabel.setBounds(20, 175, 60, 60);
        groupLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        leftPanel.add(boardingLabel);
        leftPanel.add(passengerLabel);
        leftPanel.add(passengerClassLabel);
        leftPanel.add(flightLabel);
        leftPanel.add(dateLabel);
        leftPanel.add(arrivalLabel);
        leftPanel.add(durationLabel);
        leftPanel.add(seatLabel);
        leftPanel.add(gateLabel);
        leftPanel.add(groupLabel);

        centerPanel.add(leftPanel, BorderLayout.WEST);

        // Perforated line
        JPanel perforatedPanel = new JPanel();
        perforatedPanel.setBackground(Color.WHITE);
        perforatedPanel.setPreferredSize(new Dimension(20, 0));
        perforatedPanel.setLayout(new BoxLayout(perforatedPanel, BoxLayout.Y_AXIS));
        for(int i = 0; i < 20; i++){
            JLabel dash = new JLabel("·");
            dash.setFont(new Font("Arial", Font.BOLD, 12));
            perforatedPanel.add(dash);
        }
        centerPanel.add(perforatedPanel, BorderLayout.CENTER);

        // Right section: AIR TICKET
        JPanel rightPanel = new JPanel(null);
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setPreferredSize(new Dimension(300, 0));

        JLabel ticketLabel = new JLabel("AIR TICKET");
        ticketLabel.setFont(new Font("Arial", Font.BOLD, 16));
        ticketLabel.setBounds(20, 20, 200, 20);

        JLabel pnrLabel = new JLabel("PNR: " + b.getPnr());
        pnrLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        pnrLabel.setBounds(20, 50, 250, 15);

        JLabel fromLabel = new JLabel("FROM: " + b.getFlight().getSource());
        fromLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        fromLabel.setBounds(20, 70, 250, 15);

        JLabel toLabel = new JLabel("TO: " + b.getFlight().getDestination());
        toLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        toLabel.setBounds(20, 90, 250, 15);

        JLabel flightClassLabel = new JLabel("CLASS: " + b.getFlight().getFlightClass());
        flightClassLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        flightClassLabel.setBounds(20, 110, 250, 15);

        // Airplane watermark
        JLabel watermark = new JLabel("✈", SwingConstants.CENTER);
        watermark.setFont(new Font("Arial", Font.PLAIN, 100));
        watermark.setForeground(new Color(200, 200, 200));
        watermark.setBounds(150, 50, 150, 150);

        rightPanel.add(ticketLabel);
        rightPanel.add(pnrLabel);
        rightPanel.add(fromLabel);
        rightPanel.add(toLabel);
        rightPanel.add(flightClassLabel);
        rightPanel.add(watermark);

        centerPanel.add(rightPanel, BorderLayout.EAST);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Buttons
        JPanel footer = new JPanel();
        footer.setBackground(new Color(139, 0, 0));
        JButton bookAnother = new JButton("Book Another Ticket");
        bookAnother.setBackground(Color.WHITE);
        bookAnother.setFont(new Font("Arial", Font.BOLD, 12));
        bookAnother.addActionListener(e -> {
            new SearchFrame(system, user).setVisible(true);
            dispose();
        });
        
        JButton backToDashboard = new JButton("Back to Dashboard");
        backToDashboard.setBackground(Color.WHITE);
        backToDashboard.setFont(new Font("Arial", Font.BOLD, 12));
        backToDashboard.addActionListener(e -> {
            new DashboardFrame(system, user).setVisible(true);
            dispose();
        });
        
        JButton exit = new JButton("Exit");
        exit.setBackground(Color.WHITE);
        exit.setFont(new Font("Arial", Font.BOLD, 12));
        exit.addActionListener(e -> System.exit(0));
        
        footer.add(bookAnother);
        footer.add(backToDashboard);
        footer.add(exit);
        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel);
    }
}

/* ================= MAIN ================= */

public class FlightReservationPro {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new LoginFrame(new ReservationSystem()).setVisible(true);
        });
    }
}
//Add Seat Map Colors
class ModernTheme {
    static Color PRIMARY = new Color(15, 32, 85);
    static Color ACCENT = new Color(0, 153, 255);
    static Color AVAILABLE = new Color(46, 204, 113);
    static Color BOOKED = new Color(231, 76, 60);
    static Color SELECTED = new Color(241, 196, 15);

    static Font TITLE = new Font("Segoe UI", Font.BOLD, 20);
    static Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
}
//NEW: SeatMapFrame (🔥 killer feature)
class SeatMapFrame extends JFrame {

    private ReservationSystem system;
    private User user;
    private String flightId;
    private JButton selectedSeat = null;
    private Set<Integer> bookedSeats = new HashSet<>();

    public SeatMapFrame(ReservationSystem system, User user, String flightId) {
        this.system = system;
        this.user = user;
        this.flightId = flightId;

        setTitle("Select Your Seat");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== HEADER =====
        JLabel title = new JLabel("✈ Select Seat", SwingConstants.CENTER);
        title.setFont(ModernTheme.TITLE);
        title.setOpaque(true);
        title.setBackground(ModernTheme.PRIMARY);
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        // ===== SEAT GRID =====
        JPanel grid = new JPanel(new GridLayout(6, 4, 10, 10));
        grid.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        for (int i = 1; i <= 24; i++) {
            JButton seat = createSeatButton(i);
            grid.add(seat);
        }

        add(grid, BorderLayout.CENTER);

        // ===== BOOK BUTTON =====
        JButton confirm = new JButton("Confirm Booking");
        confirm.setBackground(ModernTheme.ACCENT);
        confirm.setForeground(Color.WHITE);
        confirm.setFont(ModernTheme.NORMAL);
        add(confirm, BorderLayout.SOUTH);

        confirm.addActionListener(e -> confirmBooking());
    }

    private JButton createSeatButton(int seatNo) {
        JButton btn = new JButton(String.valueOf(seatNo));
        btn.setBackground(ModernTheme.AVAILABLE);
        btn.setFocusPainted(false);

        btn.addActionListener(e -> {
            if (bookedSeats.contains(seatNo)) return;

            if (selectedSeat != null)
                selectedSeat.setBackground(ModernTheme.AVAILABLE);

            selectedSeat = btn;
            btn.setBackground(ModernTheme.SELECTED);
        });

        return btn;
    }

    private void confirmBooking() {
        if (selectedSeat == null) {
            JOptionPane.showMessageDialog(this, "Select a seat first!");
            return;
        }

        try {
            Booking b = system.book(user, flightId, user.getUsername(), user.getUsername(), 0, "N/A", "Economy", "Today", "12:00");
            bookedSeats.add(Integer.parseInt(selectedSeat.getText()));
            selectedSeat.setBackground(ModernTheme.BOOKED);

            new TicketFrame(system, user, b).setVisible(true);
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}

/* ================= MY BOOKINGS ================= */

class BookingsFrame extends JFrame{
    public BookingsFrame(ReservationSystem system, User user){
        setTitle("My Bookings");
        setSize(800,500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel();
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        JLabel title = new JLabel("My Bookings", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"PNR", "Flight ID", "From", "To", "Passenger Class", "Date & Time", "Passenger", "Seat", "Gate", "Boarding Group"};
        DefaultTableModel model = new DefaultTableModel(cols, 0){
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.setFont(new Font("Arial", Font.PLAIN, 12));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Booking History"));
        add(scroll, BorderLayout.CENTER);

        // Populate table with user's bookings
        for(Booking b : system.getBookings()){
            if(b.getUser().getUsername().equals(user.getUsername())){
                model.addRow(new Object[]{
                        b.getPnr(), b.getFlight().getId(), b.getFlight().getSource(), b.getFlight().getDestination(),
                        b.getPassengerClass(), b.getDateTime(), b.getPassengerName(), b.getSeat(), b.getGate(), b.getBoardingGroup()
                });
            }
        }

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        JButton back = new JButton("Back to Dashboard");
        back.setBackground(Theme.BUTTON);
        back.setForeground(Color.black);
        back.setFont(new Font("Arial", Font.BOLD, 14));
        back.setFocusPainted(false);

        buttonPanel.add(back);
        add(buttonPanel, BorderLayout.SOUTH);

        back.addActionListener(e->{
            new DashboardFrame(system,user).setVisible(true);
            dispose();
        });
    }
}