package se.yrgo.userservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import se.yrgo.userservice.dto.child.ChildDto;
import se.yrgo.userservice.dto.schoolgroup.CreateSchoolGroupRequest;
import se.yrgo.userservice.dto.schoolgroup.SchoolGroupDto;
import se.yrgo.userservice.dto.schoolgroup.UpdateSchoolGroupRequest;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public SchoolGroupDto create(@Valid @RequestBody CreateSchoolGroupRequest request) {
        return schoolGroupService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public SchoolGroupDto update(@PathVariable Long id, @RequestBody UpdateSchoolGroupRequest request) {
        return schoolGroupService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        schoolGroupService.delete(id);
    }

    @PostMapping("/{id}/teachers/{teacherId}")
    @PreAuthorize("hasRole('ADMIN')")
    public SchoolGroupDto addTeacherToGroup(@PathVariable Long id, @PathVariable Long teacherId) {
        return schoolGroupService.addTeacherToGroup(id, teacherId);
    }

    @DeleteMapping("/{id}/teachers/{teacherId}")
    @PreAuthorize("hasRole('ADMIN')")
    public SchoolGroupDto removeTeacherFromGroup(@PathVariable Long id, @PathVariable Long teacherId) {
        return schoolGroupService.removeTeacherFromGroup(id, teacherId);
    }
}

