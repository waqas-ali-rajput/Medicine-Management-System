package model;

// Abstract base class for system users
public abstract class User {

    protected int id;
    protected String name;

    public User(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Each user type will implement this
    public abstract void displayInfo();

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}