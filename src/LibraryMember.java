import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class LibraryMember implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Integer memberId;
    private String fullName;
    private String email;
    private final LocalDate joinedDate;
    private final int maxBorrowLimit;
    private Integer activeLoans;
    private transient LocalDateTime lastActivityAt;

    public LibraryMember(Integer memberId, String fullName, String email, LocalDate joinedDate) {
        this(memberId, fullName, email, joinedDate, 3);
    }

    public LibraryMember(Integer memberId, String fullName, String email, LocalDate joinedDate, int maxBorrowLimit) {
        this.memberId = Objects.requireNonNull(memberId, "memberId cannot be null");
        this.fullName = Objects.requireNonNull(fullName, "fullName cannot be null");
        this.email = Objects.requireNonNull(email, "email cannot be null");
        this.joinedDate = Objects.requireNonNull(joinedDate, "joinedDate cannot be null");
        if (maxBorrowLimit <= 0) {
            throw new IllegalArgumentException("maxBorrowLimit must be positive");
        }
        this.maxBorrowLimit = maxBorrowLimit;
        this.activeLoans = 0; // Autoboxed int -> Integer
        this.lastActivityAt = LocalDateTime.now();
    }

    public Integer getMemberId() {
        return memberId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public int getMaxBorrowLimit() {
        return maxBorrowLimit;
    }

    public int getActiveLoans() {
        return activeLoans != null ? activeLoans.intValue() : 0; // Unboxed Integer -> int
    }

    public LocalDateTime getLastActivityAt() {
        return lastActivityAt;
    }

    public boolean canBorrow() {
        return getActiveLoans() < maxBorrowLimit;
    }

    public void recordBorrow() {
        if (!canBorrow()) {
            throw new IllegalStateException(fullName + " has reached the limit of " + maxBorrowLimit + " items.");
        }
        this.activeLoans = getActiveLoans() + 1;
        this.lastActivityAt = LocalDateTime.now();
    }

    public void recordReturn() {
        if (getActiveLoans() > 0) {
            this.activeLoans = getActiveLoans() - 1;
        }
        this.lastActivityAt = LocalDateTime.now();
    }

    public Period membershipDuration(LocalDate asOfDate) {
        return Period.between(joinedDate, asOfDate);
    }

    // Inner class accessing enclosing LibraryMember instance state
    public class CardFormatter {
        private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        public String format() {
            String lastActive = (lastActivityAt != null)
                    ? lastActivityAt.format(TIME_FORMAT)
                    : "N/A (restored)";
            return String.format("ID #%d | %s | Active Loans: %d/%d | Joined: %s | Last Active: %s",
                    memberId, fullName, getActiveLoans(), maxBorrowLimit, joinedDate, lastActive);
        }
    }

    // Static nested Builder class
    public static class Builder {
        private Integer memberId;
        private String fullName;
        private String email;
        private LocalDate joinedDate = LocalDate.now();
        private int maxBorrowLimit = 3;

        public Builder memberId(int memberId) {
            this.memberId = memberId; // Autoboxed int -> Integer
            return this;
        }

        public Builder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder joinedDate(LocalDate joinedDate) {
            this.joinedDate = joinedDate;
            return this;
        }

        public Builder maxBorrowLimit(int maxBorrowLimit) {
            this.maxBorrowLimit = maxBorrowLimit;
            return this;
        }

        public LibraryMember build() {
            return new LibraryMember(memberId, fullName, email, joinedDate, maxBorrowLimit);
        }
    }

    @Override
    public String toString() {
        return new CardFormatter().format();
    }
}