package com.frtahmet.events.mapper;

import com.frtahmet.events.dto.request.EventRequest;
import com.frtahmet.events.dto.response.EventResponse;
import com.frtahmet.events.entity.Event;
import com.frtahmet.events.entity.Performer;
import com.frtahmet.events.entity.User;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

public class EventMapper {

    public static EventResponse mapEventEntityToDTO(Event event) {

        return EventResponse.builder()
                .id(event.getId())
                .eventType(event.getEventType())
                .name(event.getName())
                .summary(event.getSummary())
                .description(event.getDescription())
                .startDateTime(event.getStartDateTime())
                .endDateTime(event.getEndDateTime())
                .createdByUserId(event.getCreatedByUser().getId())
                .createdAt(event.getCreatedAt())
                .updatedByUserId(event.getUpdatedByUser() != null ? event.getUpdatedByUser().getId() : null)
                .updatedAt(event.getUpdatedAt())
                .performers(event.getPerformers() != null ?
                        event.getPerformers().stream()
                                .map(PerformerMapper::mapPerformerEntityToDTO)
                                .collect(Collectors.toSet()) : null)
                .build();

    }

    public static Event mapEventDTOToEntity(EventRequest eventRequest, User createdByUser, Set<Performer> performers) {

        return Event.builder()
                .eventType(eventRequest.getEventType())
                .name(eventRequest.getName())
                .summary(eventRequest.getSummary())
                .description(eventRequest.getDescription())
                .startDateTime(eventRequest.getStartDateTime())
                .endDateTime(eventRequest.getEndDateTime())
                .createdByUser(createdByUser)
                .createdAt(LocalDateTime.now())
                .performers(performers)
                .build();
    }
}
