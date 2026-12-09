package nl.fontys.tournamentorganization.Api.Mappers;


import nl.fontys.tournamentorganization.Api.DTOs.Tournament.UpdateTournamentRequestDTO;
import nl.fontys.tournamentorganization.bll.Domains.TournamentDomain;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TournamentPatchMapper {

    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organiser", ignore = true)
    @Mapping(target = "tournamentStatus", ignore = true)
    void updateTournament(
            UpdateTournamentRequestDTO dto,
            @MappingTarget TournamentDomain tournament
    );
}
