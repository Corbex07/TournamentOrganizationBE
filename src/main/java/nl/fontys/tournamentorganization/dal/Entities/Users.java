package nl.fontys.tournamentorganization.dal.Entities;

import jakarta.persistence.*;
import nl.fontys.tournamentorganization.bll.enums.Roles;
import nl.fontys.tournamentorganization.bll.enums.TeamStatus;


@Entity
@Table(name = "users")
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username")
    private String username;

    @Column(name = "email")
    private String email;

    @Column(name = "passwordhash")
    private String passwordHash;

    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Roles role = Roles.User;

    public Users() {
    }

    public Users(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public Users(String username, String email, String passwordHash, Roles role) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }


    public Long getId() { return id; }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Team getTeam() { return team; }

    public void setId(Long id) { this.id = id; }

    public void setTeam(Team team) { this.team = team; }

    public Roles getRole() { return role; }

    public void setRole(Roles role) { this.role = role; }
}
