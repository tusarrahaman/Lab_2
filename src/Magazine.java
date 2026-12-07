import java.io.Serial;
import java.util.Objects;

public class Magazine extends MediaItem {
    @Serial
    private static final long serialVersionUID = 1L;

    private String publisher;
    private Integer issueNumber;

    public Magazine(Integer id, String title,
                    String publisher, Integer issueNumber) {
        super(id, title);
        this.publisher = Objects.requireNonNull(publisher, "Magazine publisher cannot be null");
        if (issueNumber == null || issueNumber <= 0) {
            throw new IllegalArgumentException("Magazine issueNumber must be positive");
        }
        this.issueNumber = issueNumber;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = Objects.requireNonNull(publisher, "Magazine publisher cannot be null");
    }

    public Integer getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(Integer issueNumber) {
        if (issueNumber == null || issueNumber <= 0) {
            throw new IllegalArgumentException("Magazine issueNumber must be positive");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String toString() {
        return super.toString() + " | Publisher: " + publisher + " | Issue #" + issueNumber;
    }
}