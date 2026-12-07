public class LibraryCounter {    private Integer totalItems = 0;

    // Autoboxing
    public void addItem() {
        int count = 1;
        totalItems = totalItems + count;
    }

    // Unboxing
    public int getTotalItems() {
        return totalItems;
    }
}
