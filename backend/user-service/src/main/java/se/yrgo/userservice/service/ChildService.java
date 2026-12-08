package se.yrgo.userservice.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.userservice.data.ChildRepository;
import se.yrgo.userservice.domain.Child;
import se.yrgo.userservice.dto.ChildDto;
import se.yrgo.userservice.dto.DtoMapper;

import java.util.List;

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

//    public ChildDto findById(Long id) {
//        Child child = childRepository.findById(id).orElseThrow(() ->
//                );
//
//        return Mapper.toDto(child);
//    }
}
