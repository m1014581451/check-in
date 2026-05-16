package org.example.checkin.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

@Data
public class CheckinProjectEditDTO {
    @NotNull
    private Long id;
    private String title;
    private String description;
    private Integer category;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer targetValue;
    private String coverUrl;
}