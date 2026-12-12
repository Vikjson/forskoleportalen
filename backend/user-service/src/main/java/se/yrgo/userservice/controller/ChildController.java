package se.yrgo.userservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import se.yrgo.userservice.dto.child.CreateChildRequest;
import se.yrgo.userservice.dto.child.ChildDto;
import se.yrgo.userservice.dto.child.UpdateChildRequest;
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
    public ChildDto create(@Valid @RequestBody CreateChildRequest request) {
        return childService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ChildDto update(@PathVariable Long id, @Valid @RequestBody UpdateChildRequest request) {
        return childService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        childService.delete(id);
    }
}
