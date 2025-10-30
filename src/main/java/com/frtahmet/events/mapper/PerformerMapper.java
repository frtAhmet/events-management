package com.frtahmet.events.mapper;

import com.frtahmet.events.dto.request.PerformerRequest;
import com.frtahmet.events.dto.response.PerformerResponse;
import com.frtahmet.events.entity.Performer;

public class PerformerMapper {

    public static PerformerResponse mapPerformerEntityToDTO(Performer performer) {

        return PerformerResponse.builder()
                .id(performer.getId())
                .name(performer.getName())
                .role(performer.getRole())
                .biography(performer.getBiography())
                .build();
    }

    public static Performer mapPerformerDTOToEntity(PerformerRequest performerRequest) {

        Performer performer = new Performer();
        performer.setName(performerRequest.getName());
        performer.setRole(performerRequest.getRole());
        performer.setBiography(performerRequest.getBiography());
        return performer;
    }
}
