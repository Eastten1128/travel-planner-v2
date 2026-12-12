package sw.skuniv.travelplanner.planner.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import sw.skuniv.travelplanner.planner.dto.PlannerRequest;
import sw.skuniv.travelplanner.planner.dto.PlannerResponse;
import sw.skuniv.travelplanner.planner.entity.Planner;
import sw.skuniv.travelplanner.user.entity.User;
import sw.skuniv.travelplanner.planner.repository.PlannerRepository;
import sw.skuniv.travelplanner.user.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlannerService {
    private final PlannerRepository plannerRepository;
    private final UserRepository userRepository;

    @Transactional
    public PlannerResponse createPlanner(PlannerRequest request) {
        validatePlannerDetails(request);
        if (request.getUserId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User id is required");
        }
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Planner planner = Planner.builder()
                .user(user)
                .plannerStartday(request.getPlannerStartday())
                .plannerEndday(request.getPlannerEndday())
                .plannerTitle(request.getPlannerTitle())
                .build();

        Planner saved = plannerRepository.save(planner);
        return toResponse(saved);
    }

    public PlannerResponse getPlanner(Long plannerNo) {
        Planner planner = plannerRepository.findById(plannerNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Planner not found"));
        return toResponse(planner);
    }

    public List<PlannerResponse> getPlanners(Long userId) {
        List<Planner> planners = (userId == null)
                ? plannerRepository.findAllByOrderByPlannerStartdayAsc()
                : plannerRepository.findByUserIdOrderByPlannerStartdayAsc(userId);
        return planners.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PlannerResponse updatePlanner(Long plannerNo, PlannerRequest request) {
        Planner planner = plannerRepository.findById(plannerNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Planner not found"));

        Long requestUserId = request.getUserId() != null ? request.getUserId() : planner.getUser().getId();
        if (!planner.getUser().getId().equals(requestUserId)) {
            User user = userRepository.findById(requestUserId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
            planner.setUser(user);
        }

        validatePlannerDetails(request);
        planner.update(request.getPlannerStartday(), request.getPlannerEndday(), request.getPlannerTitle());
        return toResponse(planner);
    }

    @Transactional
    public void deletePlanner(Long plannerNo) {
        if (!plannerRepository.existsById(plannerNo)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Planner not found");
        }
        plannerRepository.deleteById(plannerNo);
    }

    private PlannerResponse toResponse(Planner planner) {
        return PlannerResponse.builder()
                .plannerNo(planner.getPlannerNo())
                .userid(planner.getUser().getId())
                .plannerStartDate(planner.getPlannerStartday())
                .plannerEndDate(planner.getPlannerEndday())
                .plannerTitle(planner.getPlannerTitle())
                .build();
    }

    private void validatePlannerDetails(PlannerRequest request) {
        if (request.getPlannerStartday() == null || request.getPlannerEndday() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Planner dates are required");
        }
        if (request.getPlannerEndday().isBefore(request.getPlannerStartday())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Planner end day must be after start day");
        }
        if (!StringUtils.hasText(request.getPlannerTitle())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Planner title is required");
        }
    }
}