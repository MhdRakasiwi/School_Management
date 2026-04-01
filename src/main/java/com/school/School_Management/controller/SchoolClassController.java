package com.school.School_Management.controller;

import com.querydsl.core.types.Predicate;
import com.school.School_Management.domain.dto.SchoolClassDTO;
import com.school.School_Management.domain.view.SchoolClassView;
import com.school.School_Management.service.SchoolClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/classes")
@RequiredArgsConstructor
@Tag(name = "Class Management")
public class SchoolClassController {

    private final SchoolClassService schoolClassService;

    @GetMapping
    @Operation(summary = "List all classes with pagination and search")
    public ResponseEntity<Page<SchoolClassDTO>> getAll(
            @RequestParam(required = false) String search,
            @org.springframework.data.web.PageableDefault(sort = "name", direction = org.springframework.data.domain.Sort.Direction.ASC) org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(schoolClassService.findAll(search, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchoolClassDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(schoolClassService.findById(id));
    }

    @PostMapping
    public ResponseEntity<SchoolClassDTO> create(@RequestBody SchoolClassDTO dto) {
        return ResponseEntity.ok(schoolClassService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SchoolClassDTO> update(@PathVariable Long id, @RequestBody SchoolClassDTO dto) {
        return ResponseEntity.ok(schoolClassService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        schoolClassService.delete(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/autocomplete")
    public List<SchoolClassDTO> getAutocomplete(@RequestParam String query) {
        return schoolClassService.getAutocomplete(query);
    }
}
