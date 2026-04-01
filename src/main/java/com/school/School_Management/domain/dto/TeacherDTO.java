package com.school.School_Management.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDTO {
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "NIP is required")
    @Size(max = 50, message = "NIP must not exceed 50 characters")
    private String nip;

    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    private LocalDateTime createdAt;
}
