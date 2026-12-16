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
import se.yrgo.userservice.domain.Role;
import se.yrgo.userservice.domain.SchoolGroup;
import se.yrgo.userservice.domain.User;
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
    private final UserService userService;

    public SchoolGroupService(SchoolGroupRepository schoolGroupRepository, ChildRepository childRepository, UserService userService) {
        this.schoolGroupRepository = schoolGroupRepository;
        this.childRepository = childRepository;
        this.userService = userService;
    }

    public SchoolGroupDto findById(@NotNull Long id) {
        if (id < 1) {
            throw new IllegalArgumentException("Ogiltig ID-parameter.");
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
            throw new IllegalArgumentException("Det finns redan en grupp med det namnet.");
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
        SchoolGroup existing = getSchoolGroup(id);

        if (request.name() != null && !request.name().isBlank()) {
            existing.setClassName(request.name());
        }

        if (request.description() != null && !request.description().isBlank()) {
            existing.setDescription(request.description());
        }

        return DtoMapper.toDto(schoolGroupRepository.save(existing));
    }

    public void delete(Long id) {
        SchoolGroup existingGroup = getSchoolGroup(id);

        if (!existingGroup.getChildrenInClass().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Det finns barn registrerade på denna avdelning. " +
                            "Registrera dessa barn på en annan avdelning först, därefter kan denna avdelning tas bort.");
        }

        schoolGroupRepository.delete(existingGroup);
    }

    public SchoolGroupDto addTeacherToGroup(Long id, Long teacherId) {
        SchoolGroup existingGroup = getSchoolGroup(id);

        User teacher = userService.getUser(teacherId);
        if (teacher.getRole() != Role.TEACHER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Denna användare är inte registrerad som lärarpersonal.");
        }

        existingGroup.getTeachers().add(teacher);
        return DtoMapper.toDto(schoolGroupRepository.save(existingGroup));
    }

    public SchoolGroupDto removeTeacherFromGroup(Long id, Long teacherId) {
        SchoolGroup existingGroup = getSchoolGroup(id);

        existingGroup.getTeachers().removeIf(t -> t.getId().equals(teacherId));
        return DtoMapper.toDto(schoolGroupRepository.save(existingGroup));
    }

    private SchoolGroup getSchoolGroup(Long id) {
        return schoolGroupRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }


}
