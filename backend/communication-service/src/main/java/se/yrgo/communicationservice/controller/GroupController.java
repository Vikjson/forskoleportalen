package se.yrgo.communicationservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import se.yrgo.communicationservice.dto.ParentGroupDto;
import se.yrgo.communicationservice.dto.ParentGroupRequest;
import se.yrgo.communicationservice.service.GroupService;

import java.util.List;

@RestController
@PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupService service;

    public GroupController(GroupService service){this.service = service;}

    @GetMapping
    public List<ParentGroupDto> getAll() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParentGroupDto create(@Valid @RequestBody ParentGroupRequest request) {
        return service.create(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }


}
