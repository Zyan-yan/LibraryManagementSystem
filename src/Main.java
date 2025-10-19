public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to the Library Management System");
        System.out.println("-----------------------------------------");

        // Demonstrate Polymorphism
        Person p = new User("U001", "John Doe", "pass123", "user");
        p.displayInfo();

        LibrarySystem system = new LibrarySystem();
        system.login();
    }
}
