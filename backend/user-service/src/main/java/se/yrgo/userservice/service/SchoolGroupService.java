package se.yrgo.userservice.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.userservice.data.ChildRepository;
import se.yrgo.userservice.data.SchoolGroupRepository;
import se.yrgo.userservice.domain.SchoolGroup;
import se.yrgo.userservice.dto.DtoMapper;
import se.yrgo.userservice.dto.child.ChildDto;
import se.yrgo.userservice.dto.schoolgroup.CreateSchoolGroupRequest;
import se.yrgo.userservice.dto.schoolgroup.SchoolGroupDto;
import se.yrgo.userservice.dto.schoolgroup.UpdateSchoolGroupRequest;

import java.util.List;

@Service
@Transactional
public class SchoolGroupService {
    private final SchoolGroupRepository schoolGroupRepository;
    private final ChildRepository childRepository;

    public SchoolGroupService(SchoolGroupRepository schoolGroupRepository, ChildRepository childRepository) {
        this.schoolGroupRepository = schoolGroupRepository;
        this.childRepository = childRepository;
    }

    public SchoolGroupDto findById(@NotNull Long id) {
        if (id < 1) {
            throw new IllegalArgumentException("Invalid ID parameter.");
        }

        var group = schoolGroupRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND));

        return DtoMapper.toDto(group);
    }

    public List<SchoolGroupDto> findAll() {
        return schoolGroupRepository.findAllByOrderByClassNameAsc().stream()
                .map(DtoMapper::toDto).toList();
    }

    public List<ChildDto> findChildrenInGroup(Long id) {
        return childRepository.findByEnrolledClass_Id_OrderByFirstName(id).stream()
                .map(DtoMapper::toDto)
                .toList();
    }

    public SchoolGroupDto create(@Valid CreateSchoolGroupRequest request) {
        if (isExisting(request.name())) {
            throw new IllegalArgumentException("A group with that name already exists.");
        }

        return DtoMapper.toDto(schoolGroupRepository.save(new SchoolGroup(
                request.name(),
                request.description()
        )));
    }

    private boolean isExisting(@NotBlank String name) {
        return !schoolGroupRepository.findByClassName(name).isEmpty();
    }

    public SchoolGroupDto update(Long id, UpdateSchoolGroupRequest request) {
        SchoolGroup existing = schoolGroupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (request.name() != null && !request.name().isBlank()) {
            existing.setClassName(request.name());
        }

        if (request.description() != null && !request.description().isBlank()) {
            existing.setDescription(request.description());
        }

        return DtoMapper.toDto(schoolGroupRepository.save(existing));
    }

    public void delete(Long id) {
        SchoolGroup existingGroup = schoolGroupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        childRepository.findByEnrolledClass_Id_OrderByFirstName(id).forEach(child -> child.setEnrolledClass(null));
        schoolGroupRepository.delete(existingGroup);
    }
}
