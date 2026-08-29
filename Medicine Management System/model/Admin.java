package model;

public class Admin extends User {

    private String username;
    private String password;

    public Admin(int id, String name, String username, String password) {
        super(id, name);
        this.username = username;
        this.password = password;
    }

    // Login check
    public boolean login(String user, String pass) {
        return username.equals(user) && password.equals(pass);
    }

    public String getUsername() {
        return username;
    }

    @Override
    public void displayInfo() {
        System.out.println("Admin ID: " + id);
        System.out.println("Admin Name: " + name);
        System.out.println("Username: " + username);
    }
}