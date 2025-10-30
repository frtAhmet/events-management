package com.frtahmet.events.service;

import com.frtahmet.events.dto.request.EventRequest;
import com.frtahmet.events.dto.response.EventResponse;
import com.frtahmet.events.entity.Event;
import com.frtahmet.events.entity.Performer;
import com.frtahmet.events.entity.User;
import com.frtahmet.events.exception.ResourceNotFoundException;
import com.frtahmet.events.mapper.EventMapper;
import com.frtahmet.events.repository.EventRepository;
import com.frtahmet.events.repository.PerformerRepository;
import com.frtahmet.events.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class EventService {

    private  final EventRepository eventRepository;
    private final UserRepository userRepository;
    private final PerformerRepository performerRepository;
    private static final Logger logger = LoggerFactory.getLogger(EventService.class);

    public List<EventResponse> getAllEvents() {

        List<Event> events = eventRepository.findAll();
        logger.info("Fetched {} events from the database.", events.size());

        return events.stream()
                .map(EventMapper::mapEventEntityToDTO)
                .toList();
    }

    public EventResponse getEventById(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> {
                    logger.error("Event not found with id {}", eventId);
                    return new ResourceNotFoundException("Event not found with id: " + eventId);
                });

        logger.info("Fetched event with ID {} from the database.", eventId);
        return EventMapper.mapEventEntityToDTO(event);
    }

    public EventResponse createEvent(EventRequest eventRequest) {

        User createdByUser = userRepository.findById(eventRequest.getCreatedByUserId()).orElseThrow(() -> {
            logger.error("User not found with id {}", eventRequest.getCreatedByUserId());
            return new ResourceNotFoundException("User not found with id: " + eventRequest.getCreatedByUserId());
        });

        Set<Performer> performers = new HashSet<>();
        if(eventRequest.getPerformersIds() != null && !eventRequest.getPerformersIds().isEmpty()) {
            performers.addAll(performerRepository.findAllById(eventRequest.getPerformersIds()));
        }

        Event event = EventMapper.mapEventDTOToEntity(eventRequest, createdByUser, performers);
        Event savedEvent = eventRepository.save(event);

        logger.info("Created new event with ID {}.", savedEvent.getId());
        return EventMapper.mapEventEntityToDTO(savedEvent);
    }

    public EventResponse updateEvent(Long eventId, EventRequest eventRequest) {

        User updatedByUser = userRepository.findById(eventRequest.getUpdatedByUserId()).orElseThrow(() -> {
            logger.error("User not found with id {}", eventRequest.getUpdatedByUserId());
            return new ResourceNotFoundException("User not found with id: " + eventRequest.getUpdatedByUserId());
        });

        Event existingEvent = eventRepository.findById(eventId).orElseThrow(() -> {
            logger.error("Event not found with id {}", eventId);
            return new ResourceNotFoundException("Event not found with id: " + eventId);
        });

        existingEvent.setEventType(eventRequest.getEventType());
        existingEvent.setName(eventRequest.getName());
        existingEvent.setSummary(eventRequest.getSummary());
        existingEvent.setDescription(eventRequest.getDescription());
        existingEvent.setStartDateTime(eventRequest.getStartDateTime());
        existingEvent.setEndDateTime(eventRequest.getEndDateTime());
        existingEvent.setUpdatedByUser(updatedByUser);
        existingEvent.setUpdatedAt(LocalDateTime.now());

        if(eventRequest.getPerformersIds() != null && !eventRequest.getPerformersIds().isEmpty()) {
            Set<Performer> performers = new HashSet<>(performerRepository.findAllById(eventRequest.getPerformersIds()));
            existingEvent.setPerformers(performers);
        }

        Event updatedEvent = eventRepository.save(existingEvent);
        logger.info("Updated event with ID {}.", eventId);

        return EventMapper.mapEventEntityToDTO(updatedEvent);
    }

    public void deleteEvent(Long eventId) {

        Event existingEvent = eventRepository.findById(eventId).orElseThrow(() -> {
            logger.error("Event not found with id {}", eventId);
            return new ResourceNotFoundException("Event not found with id: " + eventId);
        });

        eventRepository.delete(existingEvent);
        logger.info("Deleted event with ID {}.", eventId);
    }
}
