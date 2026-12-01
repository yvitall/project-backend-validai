// src/main/java/com/yvital/validai/api/mapper/EventMapper.java
package com.yvital.validai.api.mapper;

import org.springframework.stereotype.Component;
import com.yvital.validai.api.dto.request.EventCreateDTO;
import com.yvital.validai.api.dto.response.EventResponseDTO;
import com.yvital.validai.domain.model.Event;

@Component
public class EventMapper {
    public Event toEntity(EventCreateDTO dto) {
        Event e = new Event();
        e.setTitle(dto.getTitle());
        e.setDescription(dto.getDescription());
        e.setDate(dto.getDate());
        e.setHour(dto.getHour());
        e.setLocation(dto.getLocation());
        e.setWorkload(dto.getWorkload());
        e.setCapacity(dto.getCapacity());
        e.setSpeakerName(dto.getSpeakerName());
        e.setSpeakerTitle(dto.getSpeakerTitle());
        return e;
    }

    public EventResponseDTO toResponse(Event e) {
        EventResponseDTO dto = new EventResponseDTO();
        dto.setId(e.getId());
        dto.setTitle(e.getTitle());
        dto.setDescription(e.getDescription());
        dto.setDate(e.getDate());
        dto.setHour(e.getHour());
        dto.setLocation(e.getLocation());
        dto.setWorkload(e.getWorkload());
        dto.setCapacity(e.getCapacity());
        dto.setSpeakerName(e.getSpeakerName());
        dto.setSpeakerTitle(e.getSpeakerTitle());
        dto.setStatus(e.getStatus());
        dto.setOrganizerName(e.getOrganizer() != null ? e.getOrganizer().getFirstName() : null);
        return dto;
    }
}