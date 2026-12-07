
package nl.fontys.tournamentorganization.dal.Entities;

import jakarta.persistence.*;
import nl.fontys.tournamentorganization.bll.enums.TeamStatus;
import org.springframework.security.core.userdetails.User;

import java.time.LocalDateTime;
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

    @ManyToOne
    @JoinColumn(name = "captain_id", nullable = false)
    private Users teamCaptain;


    @OneToMany(mappedBy = "team")
    private List<Users> teamMembers = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TeamStatus status;

    @Column(nullable = true)
    private LocalDateTime disbandedAt;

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
    public TeamStatus getStatus() {
        return status;
    }

    public void setStatus(TeamStatus status) {
        this.status = status;
    }

    public LocalDateTime getDisbandedAt() {
        return disbandedAt;
    }

    public void setDisbandedAt(LocalDateTime disbandedAt) {
        this.disbandedAt = disbandedAt;
    }
    public void setTeamId(Long teamId) {
        this.teamId = teamId;
    }

    public void addMember(Users user) {
        teamMembers.add(user);
        user.setTeam(this);
    }
}
