package se.yrgo.userservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import se.yrgo.userservice.dto.ChildCreateRequest;
import se.yrgo.userservice.dto.ChildDto;
import se.yrgo.userservice.service.ChildService;

import java.util.List;

@RestController
@RequestMapping("/api/children")
public class ChildController {
    private final ChildService childService;

    public ChildController(ChildService childService) {
        this.childService = childService;
    }

    @GetMapping
    public List<ChildDto> getAllAccessible() {
        return childService.getAllAccessible();
    }

    @GetMapping("/{id}")
    public ChildDto findById(@PathVariable Long id) {
        return childService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ChildDto create(@Valid @RequestBody ChildCreateRequest request) {
        return childService.create(request);
    }
}
