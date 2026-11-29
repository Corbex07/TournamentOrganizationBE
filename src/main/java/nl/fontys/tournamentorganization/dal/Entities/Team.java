
package nl.fontys.tournamentorganization.dal.Entities;

import jakarta.persistence.*;
import org.springframework.security.core.userdetails.User;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "team")
public class Team {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long teamId;

    @Column(nullable = false)
    private String teamName;

    @Column(unique = true, nullable = false, length = 10)
    private String inviteCode;

    @OneToOne
    @JoinColumn(name = "captain_id", nullable = false, unique = true)
    private Users teamCaptain;


    @OneToMany(mappedBy = "team")
    private List<Users> teamMembers = new ArrayList<>();

    protected Team() {
    }

    public Team(String teamName,
                String inviteCode,
                Users teamCaptain,
                List<Users> teamMembers) {
        this.teamName = teamName;
        this.inviteCode = inviteCode;
        this.teamCaptain = teamCaptain;
        this.teamMembers = new ArrayList<>(teamMembers);
    }

    public Long getTeamId() { return this.teamId; }

    public String getInviteCode() { return inviteCode; }

    public String getTeamName() {
        return teamName;
    }

    public Users getTeamCaptain() {
        return teamCaptain;
    }

    public List<Users> getTeamMembers() {
        return teamMembers;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public void addMember(Users user) {
        teamMembers.add(user);
        user.setTeam(this);
    }
}
