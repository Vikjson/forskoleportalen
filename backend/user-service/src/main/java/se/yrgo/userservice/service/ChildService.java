package se.yrgo.userservice.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.userservice.data.ChildRepository;
import se.yrgo.userservice.data.SchoolGroupRepository;
import se.yrgo.userservice.domain.Child;
import se.yrgo.userservice.domain.Role;
import se.yrgo.userservice.domain.SchoolGroup;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.dto.NewGuardian;
import se.yrgo.userservice.dto.child.CreateChildRequest;
import se.yrgo.userservice.dto.child.ChildDto;
import se.yrgo.userservice.dto.DtoMapper;
import se.yrgo.userservice.dto.child.UpdateChildRequest;
import se.yrgo.userservice.error.EntityNotFoundException;
import se.yrgo.userservice.security.CurrentUser;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ChildService {
    private final ChildRepository childRepository;
    private final UserService userService;
    private final SchoolGroupRepository schoolGroupRepository;

    public ChildService(ChildRepository childRepository, UserService userService, SchoolGroupRepository schoolGroupRepository) {
        this.childRepository = childRepository;
        this.userService = userService;
        this.schoolGroupRepository = schoolGroupRepository;
    }

    public List<ChildDto> getAllAccessible() {
        List<Child> children;

        switch (CurrentUser.getRole()) {
            case Role.ADMIN -> children = childRepository.findAll();
            case Role.TEACHER -> children = findAccessibleForTeacher();
            case Role.PARENT -> children = findAccessibleForParent();
            default -> throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Åtkomst nekad, användaren är inte auktoriserad.");
        }

        return children.stream().map(DtoMapper::toDto).toList();
    }

    private List<Child> findAccessibleForParent() {
        var parent = userService.findByEmail(CurrentUser.email());
        return childRepository.findByGuardians_Id(parent.id());
    }

    private List<Child> findAccessibleForTeacher() {
        var teacher = userService.findByEmail(CurrentUser.email());
        return childRepository.findDistinctByEnrolledClass_Teachers_Id(teacher.id());
    }

    public ChildDto findById(@NonNull Long id) {
        if (id < 1) {
            throw new IllegalArgumentException("Ogiltig ID-parameter.");
        }

        Child child = childRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Inget barn med ID " + id + " hittades."));

        if (!canAccess(child)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Användare har inte tillåtelse till denna operation.");
        }
        return DtoMapper.toDto(child);
    }

    public ChildDto create(@Valid CreateChildRequest request) {
        Child child = new Child();
        apply(child, request);

        Set<User> guardians = resolveGuardians(request.parentIds(), request.newParents());
        child.getGuardians().addAll(guardians);

        Child created = childRepository.save(child);

        return DtoMapper.toDto(created);
    }

    public ChildDto update(Long id, @Valid UpdateChildRequest request) {
        Child existing = childRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Barn hittades inte. Kunde inte uppdatera."));

        if (isNotNullOrBlank(request.firstName())) {
            existing.setFirstName(request.firstName());
        }

        if (isNotNullOrBlank(request.lastName())) {
            existing.setLastName(request.lastName());
        }

        if (request.dateOfBirth() != null) {
            existing.setDateOfBirth(request.dateOfBirth());
        }

        if (request.notes() != null) {
            existing.setNotes(request.notes());
        }

        if (request.classId() != null) {
            SchoolGroup group = schoolGroupRepository.findById(request.classId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            existing.setEnrolledClass(group);
        }

        if (request.parentIds() != null) {
            Set<User> guardians = resolveGuardians(request.parentIds(), request.newParents());
            existing.getGuardians().clear();
            existing.getGuardians().addAll(guardians);
        }

        var updated = childRepository.save(existing);
        return DtoMapper.toDto(updated);
    }

    public void delete(Long id) {
        Child child = childRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        childRepository.delete(child);
    }

    private boolean isNotNullOrBlank(String s) {
        if (s == null) {
            return false;
        }

        if (s.isBlank()) {
            return false;
        }

        return true;
    }

    private boolean canAccess(Child child) {
        if (CurrentUser.isAdmin()) {
            return true;
        }
        String userEmail = CurrentUser.email();
        boolean isParent = child.getGuardians().stream().anyMatch(g -> g.getEmail().equals(userEmail));
        boolean isTeacher = child.getEnrolledClass() != null
                && child.getEnrolledClass().getTeachers().stream().anyMatch(t -> t.getEmail().equals(userEmail));
        return isParent || isTeacher;
    }

    private void apply(Child child, CreateChildRequest request) {
        child.setFirstName(request.firstName());
        child.setLastName(request.lastName());
        child.setDateOfBirth(request.dateOfBirth());
        child.setNotes(request.notes());
        child.setEnrolledClass(schoolGroupRepository.findById(request.classId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    private Set<User> resolveGuardians(List<Long> parentIds, List<NewGuardian> newParents) {
        Set<User> guardians = new HashSet<>();

        if (parentIds != null) {
            for (Long parentId : parentIds) {
                User parent = userService.getUser(parentId);

                if (parent.getRole() != Role.PARENT) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            parent.getFullName() + " är inte registrerad som vårdnadshavare.");
                }
                guardians.add(parent);
            }
        }

        if (newParents != null) {
            newParents.forEach(g -> {
                guardians.add(userService.createGuardian(g));
            });
        }

        if (guardians.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Barnet måste ha minst en vårdnadshavare.");
        }

        return guardians;
    }



}
