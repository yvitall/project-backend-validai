// src/main/java/com/yvital/validai/api/dto/request/EventCreateDTO.java
package com.yvital.validai.api.dto.request;

import java.time.LocalDate;
import java.time.LocalTime;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventCreateDTO {
    @NotBlank
    @Size(min = 5)
    private String title;
    @NotBlank
    @Size(min = 10)
    private String description;
    @NotBlank
    @Size(min = 10)
    private String location;
    @NotNull
    private LocalDate date;
    @NotNull
    private LocalTime hour;
    @NotNull
    @Min(1)
    private Integer workload;
    @NotNull
    @Min(1)
    private Integer capacity;
    @NotBlank
    @Size(min = 3)
    private String speakerName;
    @NotBlank
    @Size(min = 3)
    private String speakerTitle;
}