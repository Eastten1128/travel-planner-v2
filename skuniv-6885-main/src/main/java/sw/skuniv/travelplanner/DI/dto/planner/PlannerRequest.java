package sw.skuniv.travelplanner.DI.dto.planner;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/*
플래너 생성, 수정 요청에서 전달되는 입력 데이터 보관
 */
@Getter
@Setter
public class PlannerRequest {
    private Long userId;
    private LocalDate plannerStartday;
    private LocalDate plannerEndday;
    private String plannerTitle;
}
