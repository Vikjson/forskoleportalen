package se.yrgo.userservice.service;

import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.userservice.data.ChildRepository;
import se.yrgo.userservice.data.SchoolGroupRepository;
import se.yrgo.userservice.domain.Child;
import se.yrgo.userservice.domain.Role;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.dto.ChildCreateRequest;
import se.yrgo.userservice.dto.ChildDto;
import se.yrgo.userservice.dto.DtoMapper;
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
            default -> throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Access denied, user not authorized.");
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
            throw new IllegalArgumentException("Invalid ID parameter.");
        }

        Child child = childRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No child could be found with ID " + id));

        if (!canAccess(child)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "User not authorized for procedure.");
        }
        return DtoMapper.toDto(child);
    }

    public ChildDto create(@Valid ChildCreateRequest request) {
        Child child = new Child();
        apply(child, request);

        Set<User> guardians = resolveGuardians(request);
        child.getGuardians().addAll(guardians);

        Child created = childRepository.save(child);

        return DtoMapper.toDto(created);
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

    private void apply(Child child, ChildCreateRequest request) {
        child.setFirstName(request.firstName());
        child.setLastName(request.lastName());
        child.setDateOfBirth(request.dateOfBirth());
        child.setNotes(request.notes());
        child.setEnrolledClass(schoolGroupRepository.findById(request.classId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND)));
    }

    private Set<User> resolveGuardians(ChildCreateRequest request) {
        Set<User> guardians = new HashSet<>();

        if (request.parentIds() != null) {
            for (Long parentId : request.parentIds()) {
                User parent = userService.getUser(parentId);

                if (parent.getRole().equals(Role.PARENT)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            parent.getFullName() + " is not registered as a guardian/parent.");
                }
                guardians.add(parent);
            }
        }

        if (request.newParents() != null) {
            request.newParents().forEach(g -> {
                guardians.add(userService.createGuardian(g));
            });
        }

        if (guardians.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Child must have at least one guardian.");
        }

        return guardians;
    }
}
