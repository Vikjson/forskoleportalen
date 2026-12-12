package se.yrgo.userservice.service;

import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.userservice.data.ChildRepository;
import se.yrgo.userservice.domain.Child;
import se.yrgo.userservice.domain.Role;
import se.yrgo.userservice.dto.ChildDto;
import se.yrgo.userservice.dto.DtoMapper;
import se.yrgo.userservice.error.EntityNotFoundException;
import se.yrgo.userservice.security.CurrentUser;

import java.util.List;

@Service
@Transactional
public class ChildService {
    private final ChildRepository childRepository;
    private final UserService userService;

    public ChildService(ChildRepository childRepository, UserService userService) {
        this.childRepository = childRepository;
        this.userService = userService;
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

//    public ChildDto create(Child child) {
//        Set<User> guardians = resolveGuardians(req);
//        child.getParents().addAll(guardians);
//        Child saved = childRepository.save(child);
//        guardians.forEach(g -> publishLinked(saved, g));
//        return DtoMapper.toDto(saved);
//    }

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
}
