package se.yrgo.userservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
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
}
