package sw.skuniv.travelplanner.todayplan.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sw.skuniv.travelplanner.todayplan.dto.TodayPlanRequest;
import sw.skuniv.travelplanner.todayplan.dto.TodayPlanResponse;
import sw.skuniv.travelplanner.planner.entity.Planner;
import sw.skuniv.travelplanner.todayplan.entity.TodayPlan;
import sw.skuniv.travelplanner.planner.repository.PlannerRepository;
import sw.skuniv.travelplanner.todayplan.repository.TodayPlanRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TodayPlanService {
    private final TodayPlanRepository todayPlanRepository;
    private final PlannerRepository plannerRepository;

    /*세부 일정 생성*/
    @Transactional
    public TodayPlanResponse createTodayPlan(TodayPlanRequest request) {
        validateRequiredFields(request);
        Planner planner = plannerRepository.findById(request.getPlannerNo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Planner not found"));
        /*Budget 검증*/
        validateBudget(request.getBudgetAmount());


        todayPlanRepository.findByPlannerPlannerNoAndTodayNo(planner.getPlannerNo(), request.getTodayNo())
                .ifPresent(plan -> { throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate today number"); });

        /*TodayPlan 생성*/
        TodayPlan todayPlan = TodayPlan.builder()
                .planner(planner)
                .todayNo(request.getTodayNo())
                .planDate(request.getPlanDate())
                .placeName(request.getPlaceName())
                .placeRef(request.getPlaceRef())
                .memo(request.getMemo())
                .budgetAmount(request.getBudgetAmount())
                .build();

        /*TodayPlan 저장*/
        TodayPlan saved = todayPlanRepository.save(todayPlan);
        /*Response*/
        return toResponse(saved);
    }

    public TodayPlanResponse getTodayPlan(Long todayPlanId) {
        TodayPlan todayPlan = todayPlanRepository.findById(todayPlanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Today plan not found"));
        return toResponse(todayPlan);
    }

    public List<TodayPlanResponse> getTodayPlansByPlanner(Long plannerNo) {
        return todayPlanRepository.findByPlannerPlannerNoOrderByTodayNoAsc(plannerNo).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public TodayPlanResponse updateTodayPlan(Long todayPlanId, TodayPlanRequest request) {
        validateRequiredFields(request);
        TodayPlan todayPlan = todayPlanRepository.findById(todayPlanId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Today plan not found"));

        Planner planner = plannerRepository.findById(request.getPlannerNo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Planner not found"));
        validateBudget(request.getBudgetAmount());

        Optional<TodayPlan> duplicated = todayPlanRepository
                .findByPlannerPlannerNoAndTodayNo(planner.getPlannerNo(), request.getTodayNo());
        if (duplicated.isPresent() && !duplicated.get().getTodayPlanId().equals(todayPlanId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate today number");
        }

        todayPlan.update(planner, request.getTodayNo(), request.getPlanDate(),
                request.getPlaceName(), request.getPlaceRef(), request.getMemo(), request.getBudgetAmount());
        return toResponse(todayPlan);
    }

    @Transactional
    public void deleteTodayPlan(Long todayPlanId) {
        if (!todayPlanRepository.existsById(todayPlanId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Today plan not found");
        }
        todayPlanRepository.deleteById(todayPlanId);
    }

    /*today_plan 생성 검증*/
    private void validateRequiredFields(TodayPlanRequest request) {
        if (request.getPlannerNo() == null || request.getTodayNo() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Planner number and today number are required");
        }
        if (request.getPlannerNo() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Planner number must be positive");
        }
        if (request.getTodayNo() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Today number must be positive");
        }
    }

    private TodayPlanResponse toResponse(TodayPlan todayPlan) {
        return TodayPlanResponse.builder()
                .todayPlanId(todayPlan.getTodayPlanId())
                .plannerNo(todayPlan.getPlanner().getPlannerNo())
                .todayNo(todayPlan.getTodayNo())
                .planDate(todayPlan.getPlanDate())
                .placeName(todayPlan.getPlaceName())
                .placeRef(todayPlan.getPlaceRef())
                .memo(todayPlan.getMemo())
                .budgetAmount(todayPlan.getBudgetAmount())
                .build();
    }

    /*예산 검증*/
    private void validateBudget(Integer budgetAmount) {
        if (budgetAmount != null && budgetAmount < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Budget must be zero or positive");
        }
    }
}