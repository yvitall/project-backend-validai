package com.yvital.validai.api.dto.response;

import java.time.LocalDate;
import java.time.LocalTime;

import com.yvital.validai.domain.enums.StatusEvent;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventResponseDTO {
    private Long id;
    private String title;
    private String description;
    private String location;
    private LocalDate date;
    private LocalTime hour;
    private Integer workload;
    private Integer capacity;
    private String speakerName;
    private String speakerTitle;
    private StatusEvent status;
    private String organizerName;
}