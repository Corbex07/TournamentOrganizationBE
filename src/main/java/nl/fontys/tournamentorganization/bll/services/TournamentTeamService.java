package nl.fontys.tournamentorganization.bll.services;

import nl.fontys.tournamentorganization.Api.DTOs.TournamentTeam.TournamentTeamResponseDTO;
import nl.fontys.tournamentorganization.Api.Exceptions.TeamNotFoundException;
import nl.fontys.tournamentorganization.Api.Exceptions.TournamentNotFoundException;
import nl.fontys.tournamentorganization.Api.Mappers.TournamentTeamDtoMapper;
import nl.fontys.tournamentorganization.bll.Domains.TeamDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;
import nl.fontys.tournamentorganization.bll.Domains.TournamentTeamDomain;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TeamRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentRepository;
import nl.fontys.tournamentorganization.dal.Repositories.Interfaces.TournamentTeamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TournamentTeamService {

    public final TournamentTeamRepository tournamentTeamRepository;

    public final TournamentRepository tournamentRepository;

    public final TeamRepository teamRepository;


    public TournamentTeamService(TournamentTeamRepository tournamentTeamRepository, TournamentRepository tournamentRepository, TeamRepository teamRepository) {
        this.tournamentTeamRepository = tournamentTeamRepository;
        this.tournamentRepository = tournamentRepository;
        this.teamRepository = teamRepository;
    }


    public TournamentTeamResponseDTO registerTeam() {


        tournamentTeamRepository.save();


    }

    public List<TournamentTeamResponseDTO> getTeams(Long tournamentId) {
    }

    public TournamentTeamResponseDTO getTeam(Long tournamentId, Long teamId) {
    }

    public void withdrawTeam(Long tournamentId, Long teamId, Long userId) {
    }
}
