package com.frtahmet.events.dto.request;

import com.frtahmet.events.enums.EventType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventRequest {

    @NotNull(message = "Event type cannot be null")
    private EventType eventType;

    @NotBlank(message = "Event name cannot be blank")
    @Size(min = 3, max = 100, message = "Event name must be between 3 and 100 characters")
    private String name;

    @NotBlank(message = "Event summary cannot be blank")
    @Size(max = 500, message = "Event summary cannot exceed 500 characters")
    private String summary;

    @NotBlank(message = "Event description cannot be blank")
    @Size(max = 2000, message = "Event description cannot exceed 2000 characters")
    private String description;

    @NotNull(message = "Event start date and time cannot be null")
    @FutureOrPresent(message = "Event start date and time must be in the present or future")
    private LocalDateTime startDateTime;

    @NotNull(message = "Event end date and time cannot be null")
    @Future(message = "Event end date and time must be in the future")
    private LocalDateTime endDateTime;

    @NotNull(message = "Event location ID cannot be null")
    private Long createdByUserId;

    private Long updatedByUserId;

    private Set<Long> performersIds;

    @AssertTrue(message = "Event end date and time must be after start date and time")
    private boolean isEndDateTimeAfterStartDateTime() {
        if (startDateTime == null || endDateTime == null) {
            return true;
        }
        return endDateTime.isAfter(startDateTime);
    }
}
