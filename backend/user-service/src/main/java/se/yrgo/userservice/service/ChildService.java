package se.yrgo.userservice.service;

import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.userservice.data.ChildRepository;
import se.yrgo.userservice.domain.Child;
import se.yrgo.userservice.domain.User;
import se.yrgo.userservice.dto.ChildDto;
import se.yrgo.userservice.dto.DtoMapper;
import se.yrgo.userservice.error.EntityNotFoundException;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class ChildService {
    private final ChildRepository childRepository;

    public ChildService(ChildRepository childRepository) {
        this.childRepository = childRepository;
    }

    public List<ChildDto> getAll() {
        List<Child> children = childRepository.findAll();

        return children.stream().map(DtoMapper::toDto).toList();
    }

    public ChildDto findById(@NonNull Long id) {
        if (id < 1) {
            throw new IllegalArgumentException("Invalid ID parameter.");
        }

        Child child = childRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("No child could be found with ID " + id));

        return DtoMapper.toDto(child);
    }

//    public ChildDto create(Child child) {
//        Set<User> guardians = resolveGuardians(req);
//        child.getParents().addAll(guardians);
//        Child saved = childRepository.save(child);
//        guardians.forEach(g -> publishLinked(saved, g));
//        return DtoMapper.toDto(saved);
//    }
}
