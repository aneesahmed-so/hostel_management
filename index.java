import java.util.ArrayList;
import java.util.Scanner;

// ---------------------------------------------------------------
// 1. STUDENT CLASS - stores details of one student
// ---------------------------------------------------------------
class Student {
    private int id;
    private String name;
    private String phone;
    private Room room;              // null if no room allocated
    private boolean feePaid = false;

    public Student(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public int getId()          { return id; }
    public String getName()     { return name; }
    public String getPhone()    { return phone; }
    public Room getRoom()       { return room; }
    public boolean isFeePaid()  { return feePaid; }

    public void setRoom(Room room)          { this.room = room; }
    public void setFeePaid(boolean paid)    { this.feePaid = paid; }

    public void display() {
        String roomText = (room == null) ? "Not allocated" : "Room " + room.getRoomNo();
        String feeText = (room == null) ? "-" : (feePaid ? "Paid" : "Pending");
        System.out.printf("ID: %-3d | %-15s | %-12s | %-13s | Fee: %s%n",
                id, name, phone, roomText, feeText);
    }
}

// ---------------------------------------------------------------
// 2. ROOM CLASS - stores details of one room
// ---------------------------------------------------------------
class Room {
    private int roomNo;
    private int capacity;           // total beds
    private int monthlyFee;
    private ArrayList<Student> students = new ArrayList<>();

    public Room(int roomNo, int capacity, int monthlyFee) {
        this.roomNo = roomNo;
        this.capacity = capacity;
        this.monthlyFee = monthlyFee;
    }

    public int getRoomNo()                  { return roomNo; }
    public int getCapacity()                { return capacity; }
    public int getMonthlyFee()              { return monthlyFee; }
    public int getOccupied()                { return students.size(); }
    public int getVacantBeds()              { return capacity - students.size(); }
    public boolean isFull()                 { return students.size() >= capacity; }
    public ArrayList<Student> getStudents() { return students; }

    public void addStudent(Student s)       { students.add(s); }
    public void removeStudent(Student s)    { students.remove(s); }

    public void display() {
        System.out.printf("Room %-4d | Beds: %d | Occupied: %d | Vacant: %d | Fee: Rs. %d%n",
                roomNo, capacity, getOccupied(), getVacantBeds(), monthlyFee);
        for (Student s : students) {
            System.out.println("            - " + s.getName() + " (ID " + s.getId() + ")");
        }
    }
}

// ---------------------------------------------------------------
// 3. HOSTEL CLASS - all the operations live here
// ---------------------------------------------------------------
class Hostel {
    private ArrayList<Student> students = new ArrayList<>();
    private ArrayList<Room> rooms = new ArrayList<>();
    private int nextStudentId = 1;

    // ----- Room operations -----
    public void addRoom(int roomNo, int capacity, int fee) {
        if (roomNo <= 0 || capacity <= 0 || fee < 0) {
            System.out.println("Invalid room details.");
        } else if (findRoom(roomNo) != null) {
            System.out.println("Room " + roomNo + " already exists.");
        } else {
            rooms.add(new Room(roomNo, capacity, fee));
            System.out.println("Room " + roomNo + " added.");
        }
    }

    public void showAllRooms() {
        if (rooms.isEmpty()) {
            System.out.println("No rooms available.");
            return;
        }
        for (Room r : rooms) r.display();
    }

    public void showVacantRooms() {
        boolean found = false;
        for (Room r : rooms) {
            if (!r.isFull()) {
                r.display();
                found = true;
            }
        }
        if (!found) System.out.println("All rooms are full.");
    }

    // ----- Student operations -----
    public void addStudent(String name, String phone) {
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        Student s = new Student(nextStudentId++, name, phone);
        students.add(s);
        System.out.println("Student registered with ID " + s.getId());
    }

    public void showAllStudents() {
        if (students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }
        for (Student s : students) s.display();
    }

    public void searchStudent(String keyword) {
        keyword = keyword.toLowerCase();
        boolean found = false;
        for (Student s : students) {
            if (s.getName().toLowerCase().contains(keyword)) {
                s.display();
                found = true;
            }
        }
        if (!found) System.out.println("No matching student found.");
    }

    public void removeStudent(int studentId) {
        Student s = findStudent(studentId);
        if (s == null) {
            System.out.println("Student not found.");
            return;
        }
        if (s.getRoom() != null) {
            s.getRoom().removeStudent(s);
            s.setRoom(null);
        }
        students.remove(s);
        System.out.println("Student removed.");
    }

    // ----- Allocation -----
    public void allocateRoom(int studentId, int roomNo) {
        Student s = findStudent(studentId);
        Room r = findRoom(roomNo);

        if (s == null || r == null) {
            System.out.println("Invalid student ID or room number.");
        } else if (s.getRoom() != null) {
            System.out.println(s.getName() + " already has Room " + s.getRoom().getRoomNo() + ".");
        } else if (r.isFull()) {
            System.out.println("Room " + roomNo + " is full.");
        } else {
            r.addStudent(s);
            s.setRoom(r);
            s.setFeePaid(false);
            System.out.println(s.getName() + " allocated to Room " + roomNo
                    + ". Monthly fee: Rs. " + r.getMonthlyFee());
        }
    }

    public void vacateRoom(int studentId) {
        Student s = findStudent(studentId);
        if (s == null) {
            System.out.println("Student not found.");
        } else if (s.getRoom() == null) {
            System.out.println(s.getName() + " has no room.");
        } else {
            int no = s.getRoom().getRoomNo();
            s.getRoom().removeStudent(s);
            s.setRoom(null);
            System.out.println(s.getName() + " vacated Room " + no + ".");
        }
    }

    // ----- Fee operations -----
    public void payFee(int studentId) {
        Student s = findStudent(studentId);
        if (s == null) {
            System.out.println("Student not found.");
        } else if (s.getRoom() == null) {
            System.out.println(s.getName() + " has no room, so no fee is due.");
        } else if (s.isFeePaid()) {
            System.out.println("Fee is already paid.");
        } else {
            s.setFeePaid(true);
            System.out.println("Fee of Rs. " + s.getRoom().getMonthlyFee()
                    + " received from " + s.getName() + ".");
        }
    }

    public void showPendingFees() {
        boolean found = false;
        for (Student s : students) {
            if (s.getRoom() != null && !s.isFeePaid()) {
                System.out.println(s.getName() + " (ID " + s.getId() + ") - Room "
                        + s.getRoom().getRoomNo() + " - Rs. " + s.getRoom().getMonthlyFee());
                found = true;
            }
        }
        if (!found) System.out.println("No pending fees.");
    }

    // ----- Statistics -----
    public void showTotals() {
        int totalBeds = 0;
        int occupied = 0;
        for (Room r : rooms) {
            totalBeds += r.getCapacity();
            occupied += r.getOccupied();
        }
        System.out.println("Total students registered : " + students.size());
        System.out.println("Total rooms               : " + rooms.size());
        System.out.println("Total beds                : " + totalBeds);
        System.out.println("Occupied beds             : " + occupied);
        System.out.println("Vacant beds               : " + (totalBeds - occupied));
    }

    public void showTotalStudents() {
        System.out.println("Total students registered: " + students.size());
    }

    public void showTotalRooms() {
        System.out.println("Total rooms: " + rooms.size());
    }

    // ----- Helper methods -----
    private Student findStudent(int id) {
        for (Student s : students) if (s.getId() == id) return s;
        return null;
    }

    private Room findRoom(int roomNo) {
        for (Room r : rooms) if (r.getRoomNo() == roomNo) return r;
        return null;
    }

    // Sample data so you can test right away
    public void loadSampleData() {
        rooms.add(new Room(101, 2, 5000));
        rooms.add(new Room(102, 3, 4000));
        rooms.add(new Room(201, 2, 6000));

        Student ali = new Student(nextStudentId++, "Ali", "03001234567");
        Student sara = new Student(nextStudentId++, "Sara", "03111234567");
        Student bilal = new Student(nextStudentId++, "Bilal", "03211234567");
        students.add(ali);
        students.add(sara);
        students.add(bilal);

        rooms.get(0).addStudent(ali);   // Ali lives in Room 101
        ali.setRoom(rooms.get(0));
    }
}

// ---------------------------------------------------------------
// 4. MAIN CLASS - shows the menu and takes user input
// ---------------------------------------------------------------
class Main {
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        Hostel hostel = new Hostel();
        hostel.loadSampleData();

        int choice;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            System.out.println();

            switch (choice) {
                case 1:
                    hostel.showTotalStudents();
                    break;
                case 2:
                    hostel.showTotalRooms();
                    break;
                case 3:
                    hostel.showTotals();
                    break;
                case 4:
                    hostel.addRoom(readInt("Room number: "), readInt("Number of beds: "),
                            readInt("Monthly fee: "));
                    break;
                case 5:
                    hostel.addStudent(readText("Student name: "), readText("Phone: "));
                    break;
                case 6:
                    hostel.allocateRoom(readInt("Student ID: "), readInt("Room number: "));
                    break;
                case 7:
                    hostel.vacateRoom(readInt("Student ID: "));
                    break;
                case 8:
                    hostel.showAllStudents();
                    break;
                case 9:
                    hostel.showAllRooms();
                    break;
                case 10:
                    hostel.showVacantRooms();
                    break;
                case 11:
                    hostel.searchStudent(readText("Search student by name: "));
                    break;
                case 12:
                    hostel.payFee(readInt("Student ID: "));
                    break;
                case 13:
                    hostel.showPendingFees();
                    break;
                case 14:
                    hostel.removeStudent(readInt("Student ID to remove: "));
                    break;
                case 0:
                    System.out.println("Thank you for using the Hostel System. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);
    }

    static void printMenu() {
        System.out.println("\n===== HOSTEL MANAGEMENT SYSTEM =====");
        System.out.println(" 1. Total Students");
        System.out.println(" 2. Total Rooms");
        System.out.println(" 3. Hostel Summary (students, rooms, beds)");
        System.out.println(" 4. Add Room");
        System.out.println(" 5. Register Student");
        System.out.println(" 6. Allocate Room to Student");
        System.out.println(" 7. Vacate Room");
        System.out.println(" 8. View All Students");
        System.out.println(" 9. View All Rooms");
        System.out.println("10. View Rooms With Vacant Beds");
        System.out.println("11. Search Student");
        System.out.println("12. Pay Fee");
        System.out.println("13. View Pending Fees");
        System.out.println("14. Remove Student");
        System.out.println(" 0. Exit");
        System.out.println("====================================");
    }

    // If there is no more input (online compilers), returns 0 so the program exits cleanly
    static int readInt(String message) {
        System.out.print(message);
        if (!sc.hasNextLine()) return 0;
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    static String readText(String message) {
        System.out.print(message);
        if (!sc.hasNextLine()) return "";
        return sc.nextLine().trim();
    }
}
