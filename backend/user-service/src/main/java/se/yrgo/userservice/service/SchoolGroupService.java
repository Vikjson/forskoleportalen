package se.yrgo.userservice.service;

import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.userservice.data.SchoolGroupRepository;
import se.yrgo.userservice.domain.SchoolGroup;
import se.yrgo.userservice.dto.DtoMapper;
import se.yrgo.userservice.dto.SchoolGroupDto;

@Service
public class SchoolGroupService {
    private final SchoolGroupRepository schoolGroupRepository;

    public SchoolGroupService(SchoolGroupRepository schoolGroupRepository) {
        this.schoolGroupRepository = schoolGroupRepository;
    }

    public SchoolGroupDto findById(@NotNull Long id) {
        if (id < 1) {
            throw new IllegalArgumentException("Invalid ID parameter.");
        }

        var group = schoolGroupRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND));

        return DtoMapper.toDto(group);
    }

}
