package sw.skuniv.travelplanner.planner.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sw.skuniv.travelplanner.planner.dto.PlannerRequest;
import sw.skuniv.travelplanner.planner.dto.PlannerResponse;
import sw.skuniv.travelplanner.planner.service.PlannerService;

import java.util.List;

/**
 * 플래너 CRUD 작업
 */
@RestController
@RequestMapping("/api/planners")
@RequiredArgsConstructor
public class PlannerController {
    private final PlannerService plannerService;

    /**
     * 새 플래너 생성
     * @param request 생성할 플래너 정보를 담은 요청 본문
     * @return 저장된 플래너를 담은 201
     */
    @PostMapping
    public ResponseEntity<PlannerResponse> createPlanner(@RequestBody PlannerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(plannerService.createPlanner(request));
    }

    /**
     * 단일 플래너 조회
     * @param plannerNo 조회할 플래너 번호
     * @return
     */
    @GetMapping("/{plannerNo}")
    public ResponseEntity<PlannerResponse> getPlanner(@PathVariable Long plannerNo) {
        return ResponseEntity.ok(plannerService.getPlanner(plannerNo));
    }

    /**
     * 시작일 오름차순으로 플래너를 조회하며 필요 시 사용자로 필터링
     * @param userId 선택적으로 전달되는 소유자 식별자
     * @return
     */
    @GetMapping
    public ResponseEntity<List<PlannerResponse>> getPlanners(@RequestParam(value = "userId", required = false) Long userId) {
        return ResponseEntity.ok(plannerService.getPlanners(userId));
    }

    /**
     * 요청 본문을 활용해 플래너 정보를 수정
     * @param plannerNo 수정할 플래너 번호
     * @param request 수정된 플래너를 담은 200 응답
     * @return
     */
    @PutMapping("/{plannerNo}")
    public ResponseEntity<PlannerResponse> updatePlanner(@PathVariable Long plannerNo, @RequestBody PlannerRequest request) {
        return ResponseEntity.ok(plannerService.updatePlanner(plannerNo, request));
    }

    /**
     *
     * @param plannerNo
     * @return 완료 시 204
     */
    @DeleteMapping("/{plannerNo}")
    public ResponseEntity<Void> deletePlanner(@PathVariable Long plannerNo) {
        plannerService.deletePlanner(plannerNo);
        return ResponseEntity.noContent().build();
    }
}