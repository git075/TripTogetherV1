package dev.anurag.TripTogether.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name="users")
@Getter
@Setter
public class User {


    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String userid;

    private String name;
    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    public User() {
    }

    public User(String id, String name, String email, String password) {
        this.userid = id;
        this.name = name;
        this.email = email;
        this.password = password;
    }

}
