package se.yrgo.communicationservice.dto;

import se.yrgo.communicationservice.domain.GroupMember;
import se.yrgo.communicationservice.domain.ParentGroup;

import java.util.List;


public record ParentGroupDto(
        Long id,
        String name,
        String description,
        List<Long> memberIds
) {

    public static ParentGroupDto from(ParentGroup parentGroup) {
        return new ParentGroupDto(
                parentGroup.getId(),
                parentGroup.getName(),
                parentGroup.getDescription(),
                parentGroup.getMembers().stream()
                        .map(GroupMember::getUserId)
                        .toList());
    }
}
