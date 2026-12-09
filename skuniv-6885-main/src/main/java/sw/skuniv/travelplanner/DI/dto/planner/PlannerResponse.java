package sw.skuniv.travelplanner.DI.dto.planner;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/*
API 응답으로 전달할 플래너 상세 정보를 캡슐화.
 */
@Getter
@Builder
public class PlannerResponse {
    private final Long plannerNo;
    private final Long userid;
    private final LocalDate plannerStartDate;
    private final LocalDate plannerEndDate;
    private final String plannerTitle;
}
