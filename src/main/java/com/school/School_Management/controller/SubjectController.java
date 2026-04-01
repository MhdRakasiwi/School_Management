package com.school.School_Management.controller;

import com.querydsl.core.types.Predicate;
import com.school.School_Management.domain.dto.SubjectDTO;
import com.school.School_Management.domain.view.SubjectView;
import com.school.School_Management.service.SubjectService;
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
@RequestMapping("/subjects")
@RequiredArgsConstructor
@Tag(name = "Subject Management")
public class SubjectController {

    private final SubjectService subjectService;

    @GetMapping
    @Operation(summary = "List all subjects with pagination and search")
    public ResponseEntity<Page<SubjectDTO>> getAll(
            @RequestParam(required = false) String search,
            @org.springframework.data.web.PageableDefault(sort = "name", direction = org.springframework.data.domain.Sort.Direction.ASC) org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(subjectService.findAll(search, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubjectDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(subjectService.findById(id));
    }

    @PostMapping
    public ResponseEntity<SubjectDTO> create(@RequestBody SubjectDTO dto) {
        return ResponseEntity.ok(subjectService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SubjectDTO> update(@PathVariable Long id, @RequestBody SubjectDTO dto) {
        return ResponseEntity.ok(subjectService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        subjectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/autocomplete")
    public ResponseEntity<List<SubjectDTO>> autocomplete(
            @RequestParam String search,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(subjectService.autocomplete(search, limit));
    }
}
