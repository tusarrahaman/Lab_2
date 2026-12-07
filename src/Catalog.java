import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static java.util.Collections.unmodifiableList;

public class Catalog<T extends Borrowable> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final List<T> items;

    public Catalog() {
        this.items = new ArrayList<>();
    }

    public void addItem(T item) {
        items.add(Objects.requireNonNull(item, "Catalog item cannot be null"));
    }

    public List<T> getItems() {
        return unmodifiableList(items);
    }

    public List<T> filterItems(Predicate<T> condition) {
        return items.stream()
                .filter(condition)
                .collect(Collectors.toList());
    }

    public void notifyMatching(Predicate<T> condition, Consumer<T> action) {
        items.stream()
                .filter(condition)
                .forEach(action);
    }

    public void displayItemTypes() {
        for (T item : items) {
            if (item instanceof Book book) {
                System.out.println("Type: Book | Author: " + book.getBookAuthor());
            } else if (item instanceof Magazine mag) {
                System.out.println("Type: Magazine | Issue #" + mag.getIssueNumber());
            } else if (item instanceof DVD dvd) {
                System.out.println("Type: DVD | Duration: " + dvd.getDuration() + " min");
            } else {
                System.out.println("Unknown media type");
            }
        }
    }
}