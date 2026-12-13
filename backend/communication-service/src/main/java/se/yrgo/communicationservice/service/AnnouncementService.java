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

import java.util.List;

@Service
@Transactional
public class AnnouncementService {

    // OBS!!! Tillfällig testlärare som simulerar den som loggat in.
    // TODO: ersätt med inloggad användare när user-service har inloggning
    private static final Long TEMP_AUTHOR_ID = 1L;
    private static final String TEMP_AUTHOR_NAME = "Inloggad lärare";

    private final ParentGroupRepository groupRepository;

    private final AnnouncementRepository repository;

    public AnnouncementService(AnnouncementRepository repository, ParentGroupRepository groupRepository) {
        this.repository = repository;
        this.groupRepository = groupRepository;
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDto> findAll() {
        return repository.findAllByOrderByCreatedAtDesc().stream()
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
        announcement.setAuthorId(TEMP_AUTHOR_ID);
        announcement.setAuthorName(TEMP_AUTHOR_NAME);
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
