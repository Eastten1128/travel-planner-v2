package sw.skuniv.travelplanner.todayplan.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * API 응답으로 일별 일정 상세 정보를 제공.
 */
@Getter
@Setter
@Builder
public class TodayPlanRequest {
    private Long plannerNo;
    private Integer todayNo;
    private LocalDate planDate;
    private String placeName;
    private String placeRef;
    private String memo;
    private Integer budgetAmount;
}
