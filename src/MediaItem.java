import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public abstract class MediaItem implements Borrowable, Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DUE_DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    protected Integer id;
    protected String title;
    protected Status status;

    protected LocalDate borrowDate;
    protected LocalDate dueDate;

    private transient LocalDateTime lastCheckedAt;

    public MediaItem(Integer id, String title) {
        this.id = id;
        this.title = title;
        this.status = Status.AVAILABLE;
        this.lastCheckedAt = LocalDateTime.now();
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDateTime getLastCheckedAt() {
        return lastCheckedAt;
    }

    public void markChecked(LocalDateTime checkTime) {
        this.lastCheckedAt = checkTime;
    }

    @Override
    public void borrow() {
        if (status == Status.AVAILABLE || status == Status.RETURNED) {
            status = Status.BORROWED;
            borrowDate = LocalDate.now();
            dueDate = borrowDate.plusDays(14);
            lastCheckedAt = LocalDateTime.now();
        }
    }

    @Override
    public void returnItem() {
        if (status == Status.BORROWED || status == Status.OVERDUE) {
            status = Status.RETURNED;
            dueDate = null;
            lastCheckedAt = LocalDateTime.now();
        }
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getFormattedDueDate() {
        if (dueDate == null) {
            return "No due date";
        }
        return dueDate.format(DUE_DATE_FORMATTER);
    }

    public Period getDuePeriodFromToday() {
        if (dueDate == null) {
            return Period.ZERO;
        }
        return Period.between(dueDate, LocalDate.now());
    }

    public long getOverdueDays() {
        if (dueDate == null || (status != Status.BORROWED && status != Status.OVERDUE)) {
            return 0;
        }
        return Math.max(0, ChronoUnit.DAYS.between(dueDate, LocalDate.now()));
    }

    @Override
    public String toString() {
        return "#" + id + " | " + title + " | " + status + " | Due: " + getFormattedDueDate();
    }
}