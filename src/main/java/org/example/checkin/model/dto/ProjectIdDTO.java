package org.example.checkin.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProjectIdDTO {
    @NotNull
    private Long projectId;
}