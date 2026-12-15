package se.yrgo.scheduleservice.security;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import se.yrgo.scheduleservice.client.UserServiceClient;
import se.yrgo.scheduleservice.dto.ScheduleDTO.ChildDto;

@Service
public class ChildAccessService {

    private final UserServiceClient userServiceClient;

    public ChildAccessService(UserServiceClient userServiceClient) {
        this.userServiceClient = userServiceClient;
    }

    public ChildDto checkChildAccess(Long childId) {

        ChildDto child = userServiceClient.getChild(childId);
        Long userId = CurrentUser.id();

        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }

        boolean isParent = CurrentUser.hasRole("PARENT")
                && child.parentIds() != null
                && child.parentIds().contains(userId);

        boolean isTeacher = CurrentUser.hasRole("TEACHER")
                && child.teacherIds() != null
                && child.teacherIds().contains(userId);

        boolean isAdmin = CurrentUser.hasRole("ADMIN");

        if (!isParent && !isTeacher && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to access this child");
        }

        return child;
    }
}