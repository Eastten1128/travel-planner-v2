package sw.skuniv.travelplanner.todayplan.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sw.skuniv.travelplanner.todayplan.dto.TodayPlanRequest;
import sw.skuniv.travelplanner.todayplan.dto.TodayPlanResponse;
import sw.skuniv.travelplanner.todayplan.service.TodayPlanService;

import java.util.List;

/**
 * 플래너에 속한 일별 일정을 관리하는 엔드포인트 제공
 */
@RestController
@RequestMapping("/api/today-plans")
@RequiredArgsConstructor
public class TodayPlanController {
    private final TodayPlanService todayPlanService;

    /**
     * 일별 일정 생성 요청을 처리하고 저장된 결과 반환
     * @param request 생성할 일별 일정 정보를 담은 요청 본문
     * @return
     */
    @PostMapping
    public ResponseEntity<TodayPlanResponse> createTodayPlan(@RequestBody TodayPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(todayPlanService.createTodayPlan(request));
    }

    /**
     * 식별자를 이용해 단일 일별 일정 조회
     * @param todayPlanId 조회할 일별 일정 ID
     * @return
     */
    @GetMapping("/{todayPlanId}")
    public ResponseEntity<TodayPlanResponse> getTodayPlan(@PathVariable Long todayPlanId) {
        return ResponseEntity.ok(todayPlanService.getTodayPlan(todayPlanId));
    }

    /**
     * 플래너에 속한 일별 일정을 일차 순번 기준으로 조회
     * @param plannerNo 부모 플래너 번호
     * @return
     */
    @GetMapping
    public ResponseEntity<List<TodayPlanResponse>> getTodayPlansByPlanner(@RequestParam("plannerNo") Long plannerNo) {
        return ResponseEntity.ok(todayPlanService.getTodayPlansByPlanner(plannerNo));
    }

    /**
     * 일별 일정 수정
     * @param todayPlanId 수정할 일별 일정 ID
     * @param request 수정된 정보를 담은 request
     * @return
     */
    @PutMapping("/{todayPlanId}")
    public ResponseEntity<TodayPlanResponse> updateTodayPlan(@PathVariable Long todayPlanId,
                                                             @RequestBody TodayPlanRequest request) {
        return ResponseEntity.ok(todayPlanService.updateTodayPlan(todayPlanId, request));
    }

    /**
     * 삭제
     * @param todayPlanId
     * @return
     */
    @DeleteMapping("/{todayPlanId}")
    public ResponseEntity<Void> deleteTodayPlan(@PathVariable Long todayPlanId) {
        todayPlanService.deleteTodayPlan(todayPlanId);
        return ResponseEntity.noContent().build();
    }
}