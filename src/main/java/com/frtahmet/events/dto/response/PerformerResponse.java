package com.frtahmet.events.dto.response;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PerformerResponse {
    private Long id;
    private String name;
    private String role;
    private String biography;
}
