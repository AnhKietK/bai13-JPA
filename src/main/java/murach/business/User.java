package murach.business;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "`User`")
public class User implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UserID")
    private Integer userId;

    @Column(name = "Email", nullable = false, unique = true, length = 100)
    private String email;
    @Column(name = "FirstName", nullable = false, length = 50)
    private String firstName;
    @Column(name = "LastName", nullable = false, length = 50)
    private String lastName;

    public Integer getUserId() {
        return userId;
    }

    public User() {
        this.email = "";
        this.firstName = "";
        this.lastName = "";
    }

    public User(String firstName, String lastName, String email) {
        this.firstName = firstName != null ? firstName : "";
        this.lastName = lastName != null ? lastName : "";
        this.email = email != null ? email : "";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
}

