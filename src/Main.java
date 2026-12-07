import librarymonitor.LibraryLogger;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;

public class Main {
    private static final String DATA_FILE = "library.dat";

    public static void main(String[] args) {
        LibraryLogger logger = new LibraryLogger();
        LibraryCounter counter = new LibraryCounter();
        Catalog<MediaItem> catalog = CatalogStorage.loadCatalog(DATA_FILE);
        for (MediaItem ignored : catalog.getItems()) {
            counter.addItem();
        }

        List<LibraryMember> members = new ArrayList<>();

        OverdueMonitor monitor = new OverdueMonitor(catalog);
        Thread monitorThread = new Thread(monitor, "OverdueMonitor-Thread");
        monitorThread.setDaemon(true);
        monitorThread.start();

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("=== Register 3 Initial Library Members ===");
            for (int i = 1; i <= 3; i++) {
                System.out.println("\nMember #" + i + ":");
                System.out.print("Enter Member ID: ");
                int memberId = Integer.parseInt(scanner.nextLine().trim());

                System.out.print("Enter Full Name: ");
                String fullName = scanner.nextLine().trim();

                System.out.print("Enter Email: ");
                String email = scanner.nextLine().trim();

                System.out.print("Enter Joined Date (YYYY-MM-DD, or Enter for " + LocalDate.now().format(ISO_LOCAL_DATE) + "): ");
                String dateInput = scanner.nextLine().trim();
                LocalDate joinedDate = dateInput.isEmpty()
                        ? LocalDate.now()
                        : LocalDate.parse(dateInput, ISO_LOCAL_DATE);

                LibraryMember member = new LibraryMember.Builder()
                        .memberId(memberId)
                        .fullName(fullName)
                        .email(email)
                        .joinedDate(joinedDate)
                        .build();

                members.add(member);
                System.out.println("Registered: " + member);
            }

            logger.logBatch("info",
                    "Registered 3 initial members",
                    "Overdue monitor thread started",
                    "Loaded catalog items: " + counter.getTotalItems());

            boolean running = true;
            while (running) {
                System.out.println("\n=== Advanced Library Catalog Menu ===");
                System.out.println("1. Add Book");
                System.out.println("2. Add Magazine");
                System.out.println("3. Add DVD");
                System.out.println("4. View All Items & Types");
                System.out.println("5. Borrow Item");
                System.out.println("6. Return Item");
                System.out.println("7. View Available Items (Lambda + Method Reference)");
                System.out.println("8. Save Snapshot to " + DATA_FILE);
                System.out.println("0. Save & Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> {
                        System.out.print("Book ID: ");
                        int id = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Title: ");
                        String title = scanner.nextLine().trim();
                        System.out.print("Author: ");
                        String author = scanner.nextLine().trim();
                        System.out.print("ISBN: ");
                        String isbn = scanner.nextLine().trim();
                        System.out.print("Description: ");
                        String desc = scanner.nextLine().trim();

                        catalog.addItem(new Book(id, title, author, isbn, desc));
                        counter.addItem();
                        logger.logBatch("info", "Added book: " + title);
                    }
                    case "2" -> {
                        System.out.print("Magazine ID: ");
                        int id = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Title: ");
                        String title = scanner.nextLine().trim();
                        System.out.print("Publisher: ");
                        String publisher = scanner.nextLine().trim();
                        System.out.print("Issue Number: ");
                        int issue = Integer.parseInt(scanner.nextLine().trim());

                        catalog.addItem(new Magazine(id, title, publisher, issue));
                        counter.addItem();
                        logger.logBatch("info", "Added magazine: " + title);
                    }
                    case "3" -> {
                        System.out.print("DVD ID: ");
                        int id = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Title: ");
                        String title = scanner.nextLine().trim();
                        System.out.print("Director: ");
                        String director = scanner.nextLine().trim();
                        System.out.print("Duration (minutes): ");
                        int duration = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Genre: ");
                        String genre = scanner.nextLine().trim();

                        catalog.addItem(new DVD(id, title, director, duration, genre));
                        counter.addItem();
                        logger.logBatch("info", "Added DVD: " + title);
                    }
                    case "4" -> {
                        catalog.getItems().forEach(LibraryLogger::printLine);
                        catalog.displayItemTypes();
                    }
                    case "5" -> {
                        System.out.print("Enter Item ID to borrow: ");
                        int itemId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Enter Member ID: ");
                        int memberId = Integer.parseInt(scanner.nextLine().trim());

                        MediaItem target = findItemById(catalog, itemId);
                        LibraryMember member = findMemberById(members, memberId);

                        if (target == null || member == null) {
                            System.out.println("Item or Member not found.");
                        } else if (!member.canBorrow()) {
                            System.out.println("Member reached borrow limit (" + member.getMaxBorrowLimit() + ").");
                        } else if (target.getStatus() == Status.BORROWED || target.getStatus() == Status.OVERDUE) {
                            System.out.println("Item is currently unavailable.");
                        } else {
                            target.borrow();
                            member.recordBorrow();
                            logger.logBatch("loan",
                                    member.getFullName() + " borrowed " + target.getTitle(),
                                    "Due date: " + target.getFormattedDueDate());
                        }
                    }
                    case "6" -> {
                        System.out.print("Enter Item ID to return: ");
                        int itemId = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Enter Member ID: ");
                        int memberId = Integer.parseInt(scanner.nextLine().trim());

                        MediaItem target = findItemById(catalog, itemId);
                        LibraryMember member = findMemberById(members, memberId);

                        if (target == null || member == null) {
                            System.out.println("Item or Member not found.");
                        } else {
                            target.returnItem();
                            member.recordReturn();
                            logger.logBatch("loan", member.getFullName() + " returned " + target.getTitle());
                        }
                    }
                    case "7" -> catalog.filterItems(item -> item.getStatus() == Status.AVAILABLE)
                            .stream()
                            .map(MediaItem::toString)
                            .forEach(LibraryLogger::printLine);
                    case "8" -> CatalogStorage.saveCatalog(catalog, DATA_FILE);
                    case "0" -> {
                        CatalogStorage.saveCatalog(catalog, DATA_FILE);
                        running = false;
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            }
        } finally {
            monitor.stopMonitor();
            try {
                monitorThread.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static MediaItem findItemById(Catalog<MediaItem> catalog, int id) {
        for (MediaItem item : catalog.getItems()) {
            if (item.getId() != null && item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    private static LibraryMember findMemberById(List<LibraryMember> members, int id) {
        for (LibraryMember m : members) {
            if (m.getMemberId() != null && m.getMemberId() == id) {
                return m;
            }
        }
        return null;
    }
}

/*OverdueMonitor monitor = new OverdueMonitor(catalog);
Thread monitorThread = new Thread(monitor, "OverdueMonitor-Thread");
monitorThread.setDaemon(true);
monitorThread.start();

// ... run menu / operations ...

monitor.stopMonitor();
monitorThread.join(2000);*/