package sw.skuniv.travelplanner.todayplan.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sw.skuniv.travelplanner.todayplan.dto.TodayPlanRequest;
import sw.skuniv.travelplanner.todayplan.dto.TodayPlanResponse;
import sw.skuniv.travelplanner.placetype.entity.PlaceType;
import sw.skuniv.travelplanner.planner.entity.Planner;
import sw.skuniv.travelplanner.todayplan.entity.TodayPlan;
import sw.skuniv.travelplanner.placetype.repository.PlaceTypeRepository;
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
    private final PlaceTypeRepository placeTypeRepository;

    @Transactional
    public TodayPlanResponse createTodayPlan(TodayPlanRequest request) {
        validateRequiredFields(request);
        Planner planner = plannerRepository.findById(request.getPlannerNo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Planner not found"));
        PlaceType placeType = getPlaceType(request.getTodayTypeCode());
        validateChronology(request);
        validateBudget(request.getBudgetAmount());

        todayPlanRepository.findByPlannerPlannerNoAndTodayNo(planner.getPlannerNo(), request.getTodayNo())
                .ifPresent(plan -> { throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate today number"); });

        TodayPlan todayPlan = TodayPlan.builder()
                .planner(planner)
                .todayNo(request.getTodayNo())
                .placeType(placeType)
                .startAt(request.getStartAt())
                .endAt(request.getEndAt())
                .placeName(request.getPlaceName())
                .placeRef(request.getPlaceRef())
                .memo(request.getMemo())
                .budgetAmount(request.getBudgetAmount())
                .build();

        TodayPlan saved = todayPlanRepository.save(todayPlan);
        return toResponse(saved);
    }

    @Transactional
    public TodayPlanResponse createTodayPlan2(TodayPlanRequest request) {
        // ✅ 공통 검증은 그대로 사용
        validateRequiredFields(request);

        Planner planner = plannerRepository.findById(request.getPlannerNo())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Planner not found"));
        PlaceType placeType = getPlaceType(request.getTodayTypeCode());
        validateChronology(request);
        validateBudget(request.getBudgetAmount());

        // 🔥 핵심 포인트:
        // - 기존 createTodayPlan()은 있으면 에러(CONFLICT) 던졌지만
        // - createTodayPlan2는 있으면 "업데이트" / 없으면 "생성"
        Optional<TodayPlan> existingOpt =
                todayPlanRepository.findByPlannerPlannerNoAndTodayNo(planner.getPlannerNo(), request.getTodayNo());

        TodayPlan todayPlan;
        if (existingOpt.isPresent()) {
            // ✅ 이미 있는 TodayPlan -> AI 일정 기준으로 덮어쓰기 or 필요한 필드만 갱신
            todayPlan = existingOpt.get();
            todayPlan.update(
                    planner,
                    request.getTodayNo(),
                    placeType,
                    request.getStartAt(),
                    request.getEndAt(),
                    request.getPlaceName(),
                    request.getPlaceRef(),
                    request.getMemo(),
                    request.getBudgetAmount()
            );
        } else {
            // ✅ 없으면 새로 생성
            todayPlan = TodayPlan.builder()
                    .planner(planner)
                    .todayNo(request.getTodayNo())
                    .placeType(placeType)
                    .startAt(request.getStartAt())
                    .endAt(request.getEndAt())
                    .placeName(request.getPlaceName())
                    .placeRef(request.getPlaceRef())
                    .memo(request.getMemo())
                    .budgetAmount(request.getBudgetAmount())
                    .build();

            todayPlanRepository.save(todayPlan);
        }

        return toResponse(todayPlan);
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
        PlaceType placeType = getPlaceType(request.getTodayTypeCode());
        validateChronology(request);
        validateBudget(request.getBudgetAmount());

        Optional<TodayPlan> duplicated = todayPlanRepository
                .findByPlannerPlannerNoAndTodayNo(planner.getPlannerNo(), request.getTodayNo());
        if (duplicated.isPresent() && !duplicated.get().getTodayPlanId().equals(todayPlanId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate today number");
        }

        todayPlan.update(planner, request.getTodayNo(), placeType, request.getStartAt(), request.getEndAt(),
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

    private PlaceType getPlaceType(Integer typeCode) {
        if (typeCode == null) {
            return null;
        }
        return placeTypeRepository.findById(typeCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Place type not found"));
    }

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
        if (request.getTodayTypeCode() != null && request.getTodayTypeCode() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Place type code must be positive");
        }
    }

    private TodayPlanResponse toResponse(TodayPlan todayPlan) {
        PlaceType placeType = todayPlan.getPlaceType();
        return TodayPlanResponse.builder()
                .todayPlanId(todayPlan.getTodayPlanId())
                .plannerNo(todayPlan.getPlanner().getPlannerNo())
                .todayNo(todayPlan.getTodayNo())
                .todayTypeCode(placeType != null ? placeType.getTypeCode() : null)
                .todayTypeName(placeType != null ? placeType.getTypeName() : null)
                .startAt(todayPlan.getStartAt())
                .endAt(todayPlan.getEndAt())
                .placeName(todayPlan.getPlaceName())
                .placeRef(todayPlan.getPlaceRef())
                .memo(todayPlan.getMemo())
                .budgetAmount(todayPlan.getBudgetAmount())
                .build();
    }

    private void validateChronology(TodayPlanRequest request) {
        if (request.getStartAt() != null && request.getEndAt() != null
                && request.getEndAt().isBefore(request.getStartAt())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
    }

    private void validateBudget(Integer budgetAmount) {
        if (budgetAmount != null && budgetAmount < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Budget must be zero or positive");
        }
    }
}