
package movieproject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
public class CinemaApp {
 private static final Scanner scanner = new Scanner(System.in);
 private static final Map<String, Movie> movies = new LinkedHashMap<>();
 private static final Map<String, Screen> screens = new LinkedHashMap<>();
 private static final Map<String, Show> shows = new LinkedHashMap<>();
 private static final Map<String, Customer> customers = new LinkedHashMap<>();
 private static final Map<String, Booking> bookings = new LinkedHashMap<>();
 private static final Map<String, ConcessionOrder> concessions = new LinkedHashMap<>();
 private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
 private static final double TAX_PERCENT = 18.0;
 public static void main(String[] args) {
 seedSampleData();
 while (true) {
 printMenu();
 int choice = readInt("Choose an option: ");
 switch (choice) {
 case 1 -> addMovie();
 case 2 -> scheduleShow();
 case 3 -> addCustomer();
 case 4 -> bookSeats();
 case 5 -> cancelBooking();
 case 6 -> orderConcessions();
 case 7 -> displayShowsAndAvailability();
 case 8 -> {
 System.out.println("Exiting. Goodbye!");
 return;
 }
 default -> System.out.println("Invalid option. Try again.");
 }
 }
 }
 private static void printMenu() {
 System.out.println("\n--- Cinema Ticketing Menu ---");
 System.out.println("1. Add Movie");
 System.out.println("2. Schedule Show");
 System.out.println("3. Add Customer");
 System.out.println("4. Book Seats");
 System.out.println("5. Cancel Booking");
 System.out.println("6. Order Concessions");
 System.out.println("7. Display Shows & Availability");
 System.out.println("8. Exit");
 }
 private static void addMovie() {
 System.out.println("\n-- Add Movie --");
 String id = readNonEmptyString("Movie ID: ");
 if (movies.containsKey(id)) {
 System.out.println("Movie with this ID already exists.");
 return;
 }
 String title = readNonEmptyString("Title: ");
 int duration = readInt("Duration (minutes): ");
 String genre = readNonEmptyString("Genre: ");
 Movie m = new Movie(id, title, duration, genre);
 movies.put(id, m);
 System.out.println("Movie added: " + m);
 }
 private static void scheduleShow() {
 System.out.println("\n-- Schedule Show --");
 if (movies.isEmpty()) {
 System.out.println("No movies available. Add a movie first.");
 return;
 }
 String showId = readNonEmptyString("Show ID: ");
 if (shows.containsKey(showId)) {
 System.out.println("Show with this ID already exists.");
 return;
 }
 System.out.println("Available Movies:");
 movies.values().forEach(m -> System.out.println(m.getId() + " - " + m.getTitle()));
 String mid = readNonEmptyString("Enter Movie ID: ");
 Movie movie = movies.get(mid);
 if (movie == null) {
 System.out.println("Invalid Movie ID.");
 return;
 }
 System.out.println("\nScreens:");
 if (screens.isEmpty()) {
 System.out.println("No screens found. You will create one.");
 createScreenInteractive();
 } else {
 screens.values().forEach(s -> System.out.println(s.getId() + " (rows:" + s.getRows() + " cols:" +
s.getCols() + ")"));
 String useExisting = readNonEmptyString("Use existing screen? (y/n): ");
 if ("y".equalsIgnoreCase(useExisting)) {
 String sid = readNonEmptyString("Enter Screen ID: ");
 if (!screens.containsKey(sid)) {
 System.out.println("Screen not found.");
 return;
 }
 } else {
 createScreenInteractive();
 }
 }
 String screenId = readNonEmptyString("Enter Screen ID to use: ");
 Screen screen = screens.get(screenId);
 if (screen == null) {
 System.out.println("Invalid Screen ID.");
 return;
 }
 String startStr = readNonEmptyString("Start time (yyyy-MM-dd HH:mm): ");
 LocalDateTime start;
 try {
 start = LocalDateTime.parse(startStr, dtf);
 } catch (Exception e) {
 System.out.println("Invalid datetime format.");
 return;
 }
 Show show = new Show(showId, movie, screen, start);
 shows.put(showId, show);
 System.out.println("Show scheduled: " + show);
 }
 private static void createScreenInteractive() {
 System.out.println("\n-- Create Screen --");
 String sid = readNonEmptyString("Screen ID: ");
 if (screens.containsKey(sid)) {
 System.out.println("Screen already exists.");
 return;
 }
 int rows = readInt("Number of rows (e.g., 4): ");
 int cols = readInt("Seats per row (e.g., 10): ");
 double baseFare = readDouble("Base fare per seat (e.g., 150.0): ");
 Screen screen = new Screen(sid, rows, cols, baseFare);
 screens.put(sid, screen);
 System.out.println("Created screen: " + screen.getId());
 }
 private static void addCustomer() {
 System.out.println("\n-- Add Customer --");
 String cid = readNonEmptyString("Customer ID: ");
 if (customers.containsKey(cid)) {
 System.out.println("Customer ID exists.");
 return;
 }
 String name = readNonEmptyString("Name: ");
 String phone = readNonEmptyString("Phone: ");
 Customer c = new Customer(cid, name, phone);
 customers.put(cid, c);
 System.out.println("Customer added: " + c);
 }
 private static void bookSeats() {
 System.out.println("\n-- Book Seats --");
 if (shows.isEmpty()) {
 System.out.println("No shows scheduled.");
 return;
 }
 displayShowsBrief();
 String showId = readNonEmptyString("Enter Show ID to book: ");
 Show show = shows.get(showId);
 if (show == null) {
 System.out.println("Invalid Show ID.");
 return;
 }
 System.out.println("Showing seat map (X = booked):");
 show.printSeatLayout();
 String custId = readNonEmptyString("Enter Customer ID (or 'new' to add): ");
 Customer customer;
 if ("new".equalsIgnoreCase(custId)) {
 String newCid = readNonEmptyString("New Customer ID: ");
 String name = readNonEmptyString("Name: ");
 String phone = readNonEmptyString("Phone: ");
 customer = new Customer(newCid, name, phone);
 customers.put(newCid, customer);
 } else {
 customer = customers.get(custId);
 if (customer == null) {
 System.out.println("Customer not found.");
 return;
 }
 }
 String seatsLine = readNonEmptyString("Enter seats to book (comma separated, e.g., A1,A2): ");
 String[] seatTokens = seatsLine.split(",");
 List<Seat> chosen = new ArrayList<>();
 for (String sTok : seatTokens) {
 sTok = sTok.trim().toUpperCase();
 Seat seat = show.getSeatByLabel(sTok);
 if (seat == null) {
 System.out.println("Seat " + sTok + " not found. Aborting booking.");
 return;
 }
 if (seat.isBooked()) {
 System.out.println("Seat " + sTok + " is already booked. Aborting booking.");
 return;
 }
 chosen.add(seat);
 }
 if (chosen.isEmpty()) {
 System.out.println("No seats selected.");
 return;
 }
 double fare = chosen.stream().mapToDouble(Seat::getPrice).sum();
 double tax = fare * TAX_PERCENT / 100.0;
 double total = fare + tax;
 System.out.printf("Fare: %.2f | Tax (%.1f%%): %.2f | Total: %.2f%n", fare, TAX_PERCENT, tax,
total);
 System.out.println("Select payment method: 1. Cash 2. Card");
 int payChoice = readInt("Choice: ");
 Payment payment;
 if (payChoice == 1) {
 payment = new CashPayment(UUID.randomUUID().toString(), total);
 } else {
 payment = new CardPayment(UUID.randomUUID().toString(), total);
 String card = readNonEmptyString("Enter Card Number (mock): ");
 ((CardPayment) payment).setCardNumber(card);
 }
 boolean ok = payment.process();
 if (!ok) {
 System.out.println("Payment failed. Booking aborted.");
 return;
 }
 synchronized (show) {
 for (Seat s : chosen) {
 if (s.isBooked()) {
 System.out.println("Race condition: seat became booked. Aborting.");
 return;
 }
 }
 for (Seat s : chosen) s.setBooked(true);
 }
 String bid = "BKG-" + (bookings.size() + 1);
 Booking booking = new Booking(bid, customer, show, chosen, fare, tax, total, payment);
 bookings.put(bid, booking);
 System.out.println("\n--- Booking Receipt ---");
 System.out.println(booking.generateReceipt());
 }
 private static void cancelBooking() {
 System.out.println("\n-- Cancel Booking --");
 if (bookings.isEmpty()) {
 System.out.println("No bookings found.");
 return;
 }
 bookings.values().forEach(b -> System.out.println(b.getId() + " | " + b.getCustomer().getName() + " |
Show: " + b.getShow().getId()));
 String bid = readNonEmptyString("Enter Booking ID to cancel: ");
 Booking b = bookings.get(bid);
 if (b == null) {
 System.out.println("Booking not found.");
 return;
 }
 synchronized (b.getShow()) {
 for (Seat s : b.getSeats()) s.setBooked(false);
 }
 bookings.remove(bid);
 System.out.println("Booking " + bid + " cancelled. Seats released.");
 System.out.println("Refund processed (simulation). Amount refunded: " + String.format("%.2f",
b.getTotal()));
 }
 private static void orderConcessions() {
 System.out.println("\n-- Concession Order --");
 String coId = "CON-" + (concessions.size() + 1);
 List<ConcessionItem> menu = ConcessionItem.getSampleMenu();
 System.out.println("Concession Menu:");
 for (int i = 0; i < menu.size(); i++) {
 ConcessionItem it = menu.get(i);
 System.out.println((i + 1) + ". " + it.getName() + " - " + it.getPrice());
 }
 Map<ConcessionItem, Integer> orderItems = new LinkedHashMap<>();
 while (true) {
 int idx = readInt("Enter item number to add (0 to finish): ");
 if (idx == 0) break;
 if (idx < 1 || idx > menu.size()) {
 System.out.println("Invalid item.");
 continue;
 }
 int qty = readInt("Quantity: ");
 if (qty <= 0) {
 System.out.println("Invalid quantity.");
 continue;
 }
 ConcessionItem it = menu.get(idx - 1);
 orderItems.merge(it, qty, Integer::sum);
 }
 if (orderItems.isEmpty()) {
 System.out.println("No items ordered.");
 return;
 }
 String link = readNonEmptyString("Link to booking? Enter Booking ID or 'no': ");
 Booking booking = null;
 if (!"no".equalsIgnoreCase(link)) {
 booking = bookings.get(link);
 if (booking == null) {
 System.out.println("Booking not found. Order will be standalone.");
 }
 }
 ConcessionOrder order = new ConcessionOrder(coId, orderItems, booking);
 concessions.put(coId, order);
 System.out.println("\n--- Concession Receipt ---");
 System.out.println(order.generateReceipt());
 }
 private static void displayShowsAndAvailability() {
 System.out.println("\n-- Shows & Availability --");
 if (shows.isEmpty()) {
 System.out.println("No shows scheduled.");
 return;
 }
 shows.values().forEach(show -> {
 System.out.println(show.brief());
 show.printSeatLayout();
 System.out.println();
 });
 }
 private static void displayShowsBrief() {
 System.out.println("\nAvailable Shows:");
 shows.values().forEach(s -> System.out.println(s.getId() + " | Movie: " + s.getMovie().getTitle() + " |
Start: " + s.getStart().format(dtf)));
 }
 private static String readNonEmptyString(String prompt) {
 while (true) {
 System.out.print(prompt);
 String line = scanner.nextLine().trim();
 if (!line.isEmpty()) return line;
 System.out.println("Input cannot be empty.");
 }
 }
 private static int readInt(String prompt) {
 while (true) {
 try {
 System.out.print(prompt);
 String line = scanner.nextLine().trim();
 return Integer.parseInt(line);
 } catch (Exception e) {
 System.out.println("Enter a valid integer.");
 }
 }
 }
 private static double readDouble(String prompt) {
 while (true) {
 try {
 System.out.print(prompt);
 String line = scanner.nextLine().trim();
 return Double.parseDouble(line);
 } catch (Exception e) {
 System.out.println("Enter a valid number.");
 }
 }
 }
 private static void seedSampleData() {
 Movie m1 = new Movie("M1", "The Great Adventure", 120, "Action");
 Movie m2 = new Movie("M2", "Space Stories", 140, "Sci-Fi");
 movies.put(m1.getId(), m1);
 movies.put(m2.getId(), m2);
 Screen s1 = new Screen("S1", 4, 8, 150.0); // 4 rows (A-D) x 8 seats
 screens.put(s1.getId(), s1);
 Show sh1 = new Show("SH1", m1, s1,
LocalDateTime.now().plusDays(1).withHour(18).withMinute(30));
 shows.put(sh1.getId(), sh1);
 Customer c1 = new Customer("C1", "Alice", "9876543210");
 customers.put(c1.getId(), c1);
 }
}
class Movie {
 private final String id;
 private final String title;
 private final int durationMinutes;
 private final String genre;
 public Movie(String id, String title, int durationMinutes, String genre) {
 this.id = id;
 this.title = title;
 this.durationMinutes = durationMinutes;
 this.genre = genre;
 }
 public String getId() { return id; }
 public String getTitle() { return title; }
 public int getDurationMinutes() { return durationMinutes; }
 public String getGenre() { return genre; }
 @Override
 public String toString() {
 return id + " | " + title + " (" + durationMinutes + "m) - " + genre;
 }
}
class Screen {
 private final String id;
 private final int rows;
 private final int cols;
 private final List<Seat> seats = new ArrayList<>();
 private final double baseFare;
 public Screen(String id, int rows, int cols, double baseFare) {
 this.id = id;
 this.rows = rows;
 this.cols = cols;
 this.baseFare = baseFare;
 generateSeats();
 }
 private void generateSeats() {
 for (int r = 0; r < rows; r++) {
 char rowChar = (char) ('A' + r);
 for (int c = 1; c <= cols; c++) {
 double price = baseFare + (r * 10); // simple model
 seats.add(new Seat("" + rowChar + c, rowChar, c, price));
 }
 }
 }
 public String getId() { return id; }
 public int getRows() { return rows; }
 public int getCols() { return cols; }
 public List<Seat> getSeats() { return Collections.unmodifiableList(seats); }
 public double getBaseFare() { return baseFare; }
 public Seat getSeatByLabel(String label) {
 for (Seat s : seats) if (s.getLabel().equalsIgnoreCase(label)) return s;
 return null;
 }
}
class Show {
 private final String id;
 private final Movie movie;
 private final Screen screen;
 private final LocalDateTime start;
 private final Map<String, Seat> seatMap = new LinkedHashMap<>();
 public Show(String id, Movie movie, Screen screen, LocalDateTime start) {
 this.id = id;
 this.movie = movie;
 this.screen = screen;
 this.start = start;
 for (Seat s : screen.getSeats()) {
 Seat clone = new Seat(s.getLabel(), s.getRow(), s.getNumber(), s.getPrice());
 seatMap.put(clone.getLabel(), clone);
 }
 }
 public String getId() { return id; }
 public Movie getMovie() { return movie; }
 public Screen getScreen() { return screen; }
 public LocalDateTime getStart() { return start; }
 public Seat getSeatByLabel(String label) {
 return seatMap.get(label.toUpperCase());
 }
 public void printSeatLayout() {
 Map<Character, List<Seat>> byRow = new TreeMap<>();
 for (Seat s : seatMap.values()) {
 byRow.computeIfAbsent(s.getRow(), k -> new ArrayList<>()).add(s);
 }
 for (Map.Entry<Character, List<Seat>> e : byRow.entrySet()) {
 System.out.print(e.getKey() + " ");
 e.getValue().sort(Comparator.comparingInt(Seat::getNumber));
 for (Seat s : e.getValue()) {
 String mark = s.isBooked() ? "X" : s.getNumber() + "";
 System.out.print(String.format("%3s", mark));
 }
 System.out.println();
 }
 }
 public String brief() {
 return "Show " + id + " | " + movie.getTitle() + " | " + start.format(CinemaApp.dtf);
 }
}
class Seat {
 private final String label;
 private final char row;
 private final int number;
 private final double price;
 private boolean booked = false;
 public Seat(String label, char row, int number, double price) {
 this.label = label.toUpperCase();
 this.row = row;
 this.number = number;
 this.price = price;
 }
 public String getLabel() { return label; }
 public char getRow() { return row; }
 public int getNumber() { return number; }
 public double getPrice() { return price; }
 public boolean isBooked() { return booked; }
 public void setBooked(boolean booked) { this.booked = booked; }
 @Override
 public String toString() {
 return label + "(" + price + ")" + (booked ? "[BOOKED]" : "");
 }
}
class Customer {
 private final String id;
 private final String name;
 private final String phone;
 public Customer(String id, String name, String phone) {
 this.id = id;
 this.name = name;
 this.phone = phone;
 }
 public String getId() { return id; }
 public String getName() { return name; }
 public String getPhone() { return phone; }
 @Override
 public String toString() {
 return id + " | " + name + " | " + phone;
 }
}
class Booking {
 private final String id;
 private final Customer customer;
 private final Show show;
 private final List<Seat> seats;
 private final double fare; // pre-tax
 private final double tax;
 private final double total;
 private final Payment payment;
 public Booking(String id, Customer customer, Show show, List<Seat> seats, double fare, double tax,
double total, Payment payment) {
 this.id = id;
 this.customer = customer;
 this.show = show;
 this.seats = new ArrayList<>(seats);
 this.fare = fare;
 this.tax = tax;
 this.total = total;
 this.payment = payment;
 }
 public String getId() { return id; }
 public Customer getCustomer() { return customer; }
 public Show getShow() { return show; }
 public List<Seat> getSeats() { return Collections.unmodifiableList(seats); }
 public double getTotal() { return total; }
 public String generateReceipt() {
 StringBuilder sb = new StringBuilder();
 sb.append("Booking ID: ").append(id).append("\n");
 sb.append("Customer: ").append(customer.getName()).append("
(").append(customer.getId()).append(")\n");
 sb.append("Show: ").append(show.getId()).append(" | Movie:
").append(show.getMovie().getTitle()).append(" | Start:
").append(show.getStart().format(CinemaApp.dtf)).append("\n");
 sb.append("Seats: ");
 for (Seat s : seats) sb.append(s.getLabel()).append(" ");
 sb.append("\n");
 sb.append(String.format("Fare: %.2f\n", fare));
 sb.append(String.format("Tax: %.2f\n", tax));
 sb.append(String.format("Total Paid: %.2f\n", total));
 sb.append("Payment Method: ").append(payment.getClass().getSimpleName()).append("\n");
 sb.append("Payment Status: ").append(payment.getStatus()).append("\n");
 return sb.toString();
 }
}
class ConcessionItem {
 private final String name;
 private final double price;
 public ConcessionItem(String name, double price) {
 this.name = name;
 this.price = price;
 }
 public String getName() { return name; }
 public double getPrice() { return price; }
 public static List<ConcessionItem> getSampleMenu() {
 List<ConcessionItem> m = new ArrayList<>();
 m.add(new ConcessionItem("Popcorn(S)", 80.0));
 m.add(new ConcessionItem("Popcorn(L)", 140.0));
 m.add(new ConcessionItem("Cold Drink", 60.0));
 m.add(new ConcessionItem("Nachos", 120.0));
 m.add(new ConcessionItem("Hotdog", 100.0));
 return m;
 }
}
class ConcessionOrder {
 private final String id;
 private final Map<ConcessionItem, Integer> items;
 private final Booking linkedBooking;
 private final LocalDateTime time;
 public ConcessionOrder(String id, Map<ConcessionItem, Integer> items, Booking linkedBooking) {
 this.id = id;
 this.items = new LinkedHashMap<>(items);
 this.linkedBooking = linkedBooking;
 this.time = LocalDateTime.now();
 }
 public String getId() { return id; }
 public double getSubtotal() {
 return items.entrySet().stream().mapToDouble(e -> e.getKey().getPrice() * e.getValue()).sum();
 }
 public String generateReceipt() {
 StringBuilder sb = new StringBuilder();
 sb.append("Concession Order ID: ").append(id).append("\n");
 sb.append("Time: ").append(time.format(CinemaApp.dtf)).append("\n");
 if (linkedBooking != null) {
 sb.append("Linked Booking: ").append(linkedBooking.getId()).append("\n");
 } else {
 sb.append("Standalone Order\n");
 }
 sb.append("Items:\n");
 items.forEach((it, qty) -> sb.append(" - ").append(it.getName()).append(" x").append(qty).append(" =
").append(String.format("%.2f", it.getPrice() * qty)).append("\n"));
 double subtotal = getSubtotal();
 sb.append(String.format("Subtotal: %.2f\n", subtotal));
 return sb.toString();
 }
}
enum PaymentStatus { PENDING, SUCCESS, FAILED }
abstract class Payment {
 private final String id;
 private final double amount;
 private PaymentStatus status = PaymentStatus.PENDING;
 public Payment(String id, double amount) {
 this.id = id;
 this.amount = amount;
 }
 public String getId() { return id; }
 public double getAmount() { return amount; }
 public PaymentStatus getStatus() { return status; }
 protected void setStatus(PaymentStatus s) { this.status = s; }
 public abstract boolean process();
}
class CashPayment extends Payment {
 public CashPayment(String id, double amount) { super(id, amount); }
 @Override
 public boolean process() {
 System.out.println("Processing cash payment of " + getAmount() + " (simulate).");
 setStatus(PaymentStatus.SUCCESS);
 return true;
 }
}
class CardPayment extends Payment {
 private String cardNumber;
 public CardPayment(String id, double amount) { super(id, amount); }
 public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
 @Override
 public boolean process() {
 if (cardNumber == null || !cardNumber.matches("\\d{12,19}")) {
 System.out.println("Invalid card number.");
 setStatus(PaymentStatus.FAILED);
 return false;
 }
 System.out.println("Processing card payment (mock) for " + getAmount());
 setStatus(PaymentStatus.SUCCESS);
 return true;
 }
}
