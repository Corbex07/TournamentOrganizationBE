package nl.fontys.tournamentorganization.bll.Domains;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TeamDomain {

    private Long teamId;
    private String teamName;
    private UserDomain teamCaptain;
    private String inviteCode;
    private List<UserDomain> teamMembers;

    public TeamDomain(Long teamId,
                      String teamName,
                      UserDomain teamCaptain,
                      String inviteCode,
                      List<UserDomain> teamMembers) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.teamCaptain = teamCaptain;
        this.inviteCode = inviteCode;
        this.teamMembers = teamMembers != null
                ? new ArrayList<>(teamMembers)
                : new ArrayList<>();
    }

    public Long getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public UserDomain getTeamCaptain() {
        return teamCaptain;
    }

    public List<UserDomain> getTeamMembers() {
        return teamMembers;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setTeamCaptain(UserDomain teamCaptain) {
        this.teamCaptain = teamCaptain;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public void setTeamMembers(List<UserDomain> teamMembers) {
        this.teamMembers = teamMembers;
    }

    public void addMember(UserDomain user) {
        teamMembers.add(user);
    }

    public boolean hasMember(Long userId) {
        return teamMembers.stream()
                .anyMatch(member -> Objects.equals(member.getId(), userId));
    }

}