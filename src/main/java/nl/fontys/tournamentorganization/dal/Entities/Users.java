package nl.fontys.tournamentorganization.dal.Entities;

import jakarta.persistence.*;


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

    public Users() {
    }

    public Users(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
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
}
