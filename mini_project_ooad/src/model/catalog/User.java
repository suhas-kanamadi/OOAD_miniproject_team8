package model.catalog;

import java.util.Objects;
import model.observer.MovieObserver;

public class User {
    private final String id;
    private final String name;
    private final String email;
    private final String password;
    private final UserRole role;
    private boolean blocked;

    public User(String id, String name, String email, String password, UserRole role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public boolean passwordMatches(String rawPassword) {
        return Objects.equals(password, rawPassword);
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }
}
