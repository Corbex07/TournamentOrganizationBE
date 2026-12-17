package nl.fontys.tournamentorganization.bll.Domains;

import nl.fontys.tournamentorganization.bll.enums.Roles;

public class UserDomain {

    private Long id;

    private String username;

    private String email;

    private String passwordHash;

    private Long teamId;

    private Roles role = Roles.User;

    public UserDomain(
            Long id,
            String username,
            String email,
            String passwordHash,
            Roles role
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public UserDomain(
            Long id,
            String username,
            String email,
            String passwordHash
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public UserDomain(
            String username,
            String email,
            String passwordHash
    ) {
        this(
                null,
                username,
                email,
                passwordHash
        );
    }

    public UserDomain() {

    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getTeamId() { return teamId; }

    public void setTeamId(Long teamId) { this.teamId = teamId; }

    public Roles getRole() { return role; }

    public void setRole(Roles role) { this.role = role; }

}