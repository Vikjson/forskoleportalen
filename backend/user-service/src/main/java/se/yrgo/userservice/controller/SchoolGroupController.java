package se.yrgo.userservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import se.yrgo.userservice.dto.child.ChildDto;
import se.yrgo.userservice.dto.schoolgroup.SchoolGroupDto;
import se.yrgo.userservice.service.SchoolGroupService;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class SchoolGroupController {
    private final SchoolGroupService schoolGroupService;

    public SchoolGroupController(SchoolGroupService schoolGroupService) {
        this.schoolGroupService = schoolGroupService;
    }

    @GetMapping
    public List<SchoolGroupDto> getAll() {
        return schoolGroupService.findAll();
    }

    @GetMapping("/{id}")
    public SchoolGroupDto findById(@PathVariable Long id) {
        return schoolGroupService.findById(id);
    }

    @GetMapping("/{id}/children")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public List<ChildDto> getChildrenInGroup(@PathVariable Long id) {
        return schoolGroupService.findChildrenInGroup(id);
    }
}

