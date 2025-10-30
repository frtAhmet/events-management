package com.frtahmet.events.service;

import com.frtahmet.events.dto.request.PerformerRequest;
import com.frtahmet.events.dto.response.PerformerResponse;
import com.frtahmet.events.entity.Performer;
import com.frtahmet.events.exception.ResourceNotFoundException;
import com.frtahmet.events.repository.PerformerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PerformerServiceTest {

    @Mock
    private PerformerRepository performerRepository;

    @InjectMocks
    private PerformerService performerService;

    private Performer performer;

    @BeforeEach
    void setUp() {
        performer = Performer.builder()
                .id(1L)
                .name("Test Performer")
                .build();
    }

    // --- GET ALL PERFORMERS ---
    @Test
    void getAllPerformers_shouldReturnPerformers() {
        when(performerRepository.findAll()).thenReturn(List.of(performer));

        var performers = performerService.getAllPerformers();

        assertNotNull(performers);
        assertEquals(1, performers.size());
        assertEquals("Test Performer", performers.get(0).getName());
        verify(performerRepository, times(1)).findAll();
    }

    // --- GET PERFORMER BY ID (FOUND) ---
    @Test
    void getPerformerById_shouldReturnPerformer_whenFound() {
        when(performerRepository.findById(1L)).thenReturn(Optional.of(performer));

        PerformerResponse response = performerService.getPerformerById(1L);

        assertNotNull(response);
        assertEquals(performer.getName(), response.getName());
        verify(performerRepository, times(1)).findById(1L);
    }

    // --- GET PERFORMER BY ID (NOT FOUND) ---
    @Test
    void getPerformerById_shouldThrowException_whenNotFound() {
        when(performerRepository.findById(2L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> performerService.getPerformerById(2L));

        assertEquals("Performer not found with id: 2", exception.getMessage());
        verify(performerRepository, times(1)).findById(2L);
    }

    // --- CREATE PERFORMER ---
    @Test
    void createPerformer_shouldCreateSuccessfully() {
        PerformerRequest request = PerformerRequest.builder()
                .name("New Performer")
                .build();

        when(performerRepository.save(any(Performer.class)))
                .thenAnswer(invocation -> {
                    Performer p = invocation.getArgument(0);
                    p.setId(1L);
                    return p;
                });

        PerformerResponse response = performerService.createPerformer(request);

        assertNotNull(response);
        assertEquals("New Performer", response.getName());
        assertEquals(1L, response.getId());
        verify(performerRepository, times(1)).save(any(Performer.class));
    }

    // --- UPDATE PERFORMER (FOUND) ---
    @Test
    void updatePerformer_shouldUpdateSuccessfully_whenFound() {
        when(performerRepository.findById(performer.getId())).thenReturn(Optional.of(performer));
        when(performerRepository.save(any(Performer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PerformerRequest updateRequest = PerformerRequest.builder()
                .name("Updated Performer")
                .build();

        PerformerResponse updated = performerService.updatePerformer(performer.getId(), updateRequest);

        assertNotNull(updated);
        assertEquals("Updated Performer", updated.getName());

        verify(performerRepository, times(1)).findById(performer.getId());
        verify(performerRepository, times(1)).save(any(Performer.class));
    }

    // --- UPDATE PERFORMER (NOT FOUND) ---
    @Test
    void updatePerformer_shouldThrowException_whenNotFound() {
        when(performerRepository.findById(999L)).thenReturn(Optional.empty());

        PerformerRequest updateRequest = PerformerRequest.builder()
                .name("Doesn't Matter")
                .build();

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> performerService.updatePerformer(999L, updateRequest));

        assertEquals("Performer not found with id: 999", exception.getMessage());
        verify(performerRepository, times(1)).findById(999L);
        verify(performerRepository, never()).save(any(Performer.class));
    }

    // --- DELETE PERFORMER (FOUND) ---
    @Test
    void deletePerformer_shouldDeleteSuccessfully_whenFound() {
        when(performerRepository.findById(performer.getId())).thenReturn(Optional.of(performer));

        performerService.deletePerformer(performer.getId());

        verify(performerRepository, times(1)).findById(performer.getId());
        verify(performerRepository, times(1)).delete(performer);
    }

    // --- DELETE PERFORMER (NOT FOUND) ---
    @Test
    void deletePerformer_shouldThrowException_whenNotFound() {
        when(performerRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> performerService.deletePerformer(999L));

        assertEquals("Performer not found with id: 999", exception.getMessage());
        verify(performerRepository, times(1)).findById(999L);
        verify(performerRepository, never()).delete(any(Performer.class));
    }
}
