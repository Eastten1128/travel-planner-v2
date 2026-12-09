package sw.skuniv.travelplanner.DI.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import sw.skuniv.travelplanner.DI.dto.planner.PlannerResponse;
import sw.skuniv.travelplanner.DI.dto.todayplan.TodayPlanResponse;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AutoPlanResponseDTO {
    private PlannerResponse planner;            // 새로 생성된 플래너
    private List<TodayPlanResponse> todayPlans; // 생성된 일별 일정들
    private List<PlaceDTO> places;             // GPT가 추천했던 장소 정보
    private String speech;                     // 설명 문장
}
