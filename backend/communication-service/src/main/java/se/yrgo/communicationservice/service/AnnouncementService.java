package se.yrgo.communicationservice.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.communicationservice.data.AnnouncementRepository;
import se.yrgo.communicationservice.data.ParentGroupRepository;
import se.yrgo.communicationservice.domain.Announcement;
import se.yrgo.communicationservice.domain.ParentGroup;
import se.yrgo.communicationservice.domain.TargetType;
import se.yrgo.communicationservice.dto.AnnouncementDto;
import se.yrgo.communicationservice.dto.AnnouncementRequest;
import se.yrgo.communicationservice.security.CurrentUser;

import java.util.List;

@Service
@Transactional
public class AnnouncementService {
    private final ParentGroupRepository groupRepository;
    private final AnnouncementRepository repository;

    public AnnouncementService(AnnouncementRepository repository, ParentGroupRepository groupRepository) {
        this.repository = repository;
        this.groupRepository = groupRepository;
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDto> findAll() {
        List<Announcement> announcements;

        if (CurrentUser.hasRole("PARENT")) {
            announcements = repository.findFeedForParent(
                    CurrentUser.id(),
                    TargetType.ALL,
                    TargetType.GROUP);

        } else {
            announcements = repository.findAllByOrderByCreatedAtDesc();
        }

        return announcements.stream()
                .map(AnnouncementDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public AnnouncementDto findById(Long id) {
        return AnnouncementDto.from(getOrThrow(id));
    }

    public AnnouncementDto create(AnnouncementRequest request) {
        Announcement announcement = new Announcement();
        apply(announcement, request);
        announcement.setAuthorId(CurrentUser.id());
        announcement.setAuthorName(CurrentUser.name());
        return AnnouncementDto.from(repository.save(announcement));
    }

    public AnnouncementDto update(Long id, AnnouncementRequest request) {
        Announcement announcement = getOrThrow(id);
        apply(announcement, request);
        return AnnouncementDto.from(announcement);
    }

    public void delete(Long id) {
        repository.delete(getOrThrow(id));
    }

    private Announcement getOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utskicket finns inte"));
    }

    private void apply(Announcement announcement, AnnouncementRequest request) {
        announcement.setTitle(request.title());
        announcement.setContent(request.content());
        announcement.setTargetType(request.targetType());

        if (request.targetType() == TargetType.ALL) {
            announcement.setTargetId(null);
            announcement.setTargetName("Alla");
        } else {
            if (request.targetId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Välj vem utskicket ska gå till");
            }

            announcement.setTargetId(request.targetId());

            if (request.targetType() == TargetType.GROUP) {
                ParentGroup group = groupRepository.findById(request.targetId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Gruppen finns inte"));
                announcement.setTargetName(group.getName());
            } else {
                announcement.setTargetName(request.targetName());
            }

        }
    }

}
