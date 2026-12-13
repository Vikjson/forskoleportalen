package se.yrgo.communicationservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.communicationservice.data.ParentGroupRepository;
import se.yrgo.communicationservice.domain.GroupMember;
import se.yrgo.communicationservice.domain.ParentGroup;
import se.yrgo.communicationservice.dto.ParentGroupDto;
import se.yrgo.communicationservice.dto.ParentGroupRequest;

import java.util.List;

@Service
@Transactional
public class GroupService {

    private final ParentGroupRepository repository;

    public GroupService(ParentGroupRepository repository){this.repository = repository;}

    @Transactional(readOnly = true)
    public List<ParentGroupDto> findAll(){
        return repository.findAll().stream()
                .map(ParentGroupDto::from)
                .toList();
    }

    public ParentGroupDto create(ParentGroupRequest request) {
        ParentGroup group = new ParentGroup();
        group.setName(request.name());
        group.setDescription(request.description());
        //TODO: sätt riktigt ID
        group.setCreatedById(1L);   // tillfälligt, tills inloggningen finns

        for (Long userId : request.memberIds()) {
            GroupMember member = new GroupMember();
            member.setUserId(userId);
            member.setGroup(group);
            group.getMembers().add(member);

        }

        return ParentGroupDto.from(repository.save(group));
    }

    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private ParentGroup getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gruppen finns inte"));
    }

}
