package com.frtahmet.events.service;

import com.frtahmet.events.dto.request.EventRequest;
import com.frtahmet.events.dto.response.EventResponse;
import com.frtahmet.events.entity.Event;
import com.frtahmet.events.entity.Performer;
import com.frtahmet.events.entity.User;
import com.frtahmet.events.enums.EventType;
import com.frtahmet.events.exception.ResourceNotFoundException;
import com.frtahmet.events.repository.EventRepository;
import com.frtahmet.events.repository.PerformerRepository;
import com.frtahmet.events.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PerformerRepository performerRepository;

    @InjectMocks
    private EventService eventService;

    private User user;
    private Event event;
    private EventRequest eventRequest;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).build();

        startDate = LocalDateTime.of(2025, 10, 30, 12, 0);
        endDate = startDate.plusDays(1);

        eventRequest = EventRequest.builder()
                .eventType(EventType.CONCERT)
                .name("Test Event")
                .summary("Test Summary")
                .description("Test Description")
                .startDateTime(startDate)
                .endDateTime(endDate)
                .createdByUserId(1L)
                .performersIds(new HashSet<>())
                .build();

        event = Event.builder()
                .id(1L)
                .eventType(eventRequest.getEventType())
                .name(eventRequest.getName())
                .summary(eventRequest.getSummary())
                .description(eventRequest.getDescription())
                .startDateTime(eventRequest.getStartDateTime())
                .endDateTime(eventRequest.getEndDateTime())
                .createdByUser(user)
                .updatedByUser(user)
                .createdAt(LocalDateTime.now())
                .performers(new HashSet<>())
                .build();
    }

    // --- GET ALL EVENTS ---
    @Test
    void getAllEvents_shouldReturnEvents() {
        when(eventRepository.findAll()).thenReturn(List.of(event));

        var events = eventService.getAllEvents();

        assertNotNull(events);
        assertEquals(1, events.size());
        assertEquals("Test Event", events.get(0).getName());
        verify(eventRepository, times(1)).findAll();
    }

    // --- GET EVENT BY ID (FOUND) ---
    @Test
    void getEventById_shouldReturnEvent_whenFound() {
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        EventResponse response = eventService.getEventById(1L);

        assertNotNull(response);
        assertEquals(event.getName(), response.getName());
        verify(eventRepository, times(1)).findById(1L);
    }

    // --- GET EVENT BY ID (NOT FOUND) ---
    @Test
    void getEventById_shouldThrowException_whenNotFound() {
        when(eventRepository.findById(2L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> eventService.getEventById(2L));

        assertEquals("Event not found with id: 2", exception.getMessage());
        verify(eventRepository, times(1)).findById(2L);
    }

    // --- CREATE EVENT ---
    @Test
    void createEvent_shouldCreateSuccessfully() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        Performer p1 = Performer.builder().id(1L).name("Performer 1").build();
        Performer p2 = Performer.builder().id(2L).name("Performer 2").build();
        List<Performer> allPerformers = List.of(p1, p2);

        EventRequest request = EventRequest.builder()
                .name("Concert")
                .performersIds(Set.of(1L, 2L))
                .createdByUserId(user.getId())
                .build();

        when(performerRepository.findAllById(request.getPerformersIds()))
                .thenReturn(allPerformers);

        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EventResponse response = eventService.createEvent(request);

        assertNotNull(response);
        assertEquals(request.getName(), response.getName());
        assertEquals(2, response.getPerformers().size());

        verify(userRepository, times(1)).findById(user.getId());
        verify(performerRepository, times(1)).findAllById(request.getPerformersIds());
        verify(eventRepository, times(1)).save(any(Event.class));
    }

    // --- UPDATE EVENT (FOUND) ---
    @Test
    void updateEvent_shouldUpdateSuccessfully_whenFound() {
        when(eventRepository.findById(event.getId())).thenReturn(Optional.of(event));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(eventRepository.save(any(Event.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LocalDateTime newStart = startDate.plusDays(3);
        LocalDateTime newEnd = endDate.plusDays(3);

        EventRequest updateRequest = EventRequest.builder()
                .eventType(EventType.CONCERT)
                .name("Updated Event")
                .summary("Updated Summary")
                .description("Updated Description")
                .startDateTime(newStart)
                .endDateTime(newEnd)
                .createdByUserId(user.getId())
                .updatedByUserId(user.getId())
                .performersIds(new HashSet<>())
                .build();

        EventResponse updatedEvent = eventService.updateEvent(event.getId(), updateRequest);

        assertNotNull(updatedEvent);
        assertEquals(updateRequest.getSummary(), updatedEvent.getSummary());
        assertEquals(updateRequest.getDescription(), updatedEvent.getDescription());

        verify(eventRepository, times(1)).findById(event.getId());
        verify(eventRepository, times(1)).save(any(Event.class));
    }

    // --- UPDATE EVENT (NOT FOUND) ---
    @Test
    void updateEvent_shouldThrowException_whenEventNotFound() {
        Long nonExistentEventId = 999L;
        Long existingUserId = 1L;

        User mockUser = User.builder().id(existingUserId).build();

        // UserRepository mock'lu, böylece User bulunacak ve Event kontrolüne geçilecek
        when(userRepository.findById(existingUserId)).thenReturn(Optional.of(mockUser));

        // EventRepository boş dönecek
        when(eventRepository.findById(nonExistentEventId)).thenReturn(Optional.empty());

        EventRequest updateRequest = EventRequest.builder()
                .eventType(EventType.CONCERT)
                .name("Doesn't Matter")
                .summary("No Summary")
                .description("No Description")
                .startDateTime(LocalDateTime.now().plusDays(1))
                .endDateTime(LocalDateTime.now().plusDays(2))
                .createdByUserId(existingUserId)
                .updatedByUserId(existingUserId)
                .performersIds(new HashSet<>())
                .build();

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> eventService.updateEvent(nonExistentEventId, updateRequest));

        assertEquals("Event not found with id: " + nonExistentEventId, exception.getMessage());

        verify(userRepository, times(1)).findById(existingUserId);
        verify(eventRepository, times(1)).findById(nonExistentEventId);
        verify(eventRepository, never()).save(any(Event.class));
    }



    // --- DELETE EVENT (FOUND) ---
    @Test
    void deleteEvent_shouldDeleteSuccessfully_whenFound() {
        when(eventRepository.findById(event.getId())).thenReturn(Optional.of(event));

        eventService.deleteEvent(event.getId());

        verify(eventRepository, times(1)).findById(event.getId());
        verify(eventRepository, times(1)).delete(event);
    }

    // --- DELETE EVENT (NOT FOUND) ---
    @Test
    void deleteEvent_shouldThrowException_whenNotFound() {
        when(eventRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> eventService.deleteEvent(999L));

        assertEquals("Event not found with id: 999", exception.getMessage());
        verify(eventRepository, times(1)).findById(999L);
    }
}
