import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Book extends MediaItem implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String bookAuthor;
    private String bookISBN;
    private String bookDescription;

    public Book(Integer id, String title, String bookAuthor, String bookISBN, String bookDescription) {
        super(id, title);
        this.bookAuthor = Objects.requireNonNull(bookAuthor, "bookAuthor cannot be null");
        this.bookISBN = Objects.requireNonNull(bookISBN, "bookISBN cannot be null");
        this.bookDescription = bookDescription != null ? bookDescription : "";
    }

    public String getBookAuthor() {
        return bookAuthor;
    }

    public void setBookAuthor(String bookAuthor) {
        this.bookAuthor = Objects.requireNonNull(bookAuthor, "bookAuthor cannot be null");
    }

    public String getBookISBN() {
        return bookISBN;
    }

    public void setBookISBN(String bookISBN) {
        this.bookISBN = Objects.requireNonNull(bookISBN, "bookISBN cannot be null");
    }

    public String getBookDescription() {
        return bookDescription;
    }

    public void setBookDescription(String bookDescription) {
        this.bookDescription = bookDescription != null ? bookDescription : "";
    }

    @Override
    public String toString() {
        return super.toString() + " | Author: " + bookAuthor + " | ISBN: " + bookISBN;
    }
}