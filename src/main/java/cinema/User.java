package cinema;

public record User(long id, String name) {
    public User {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid name");
        }
    }
}
