package sw.skuniv.travelplanner.DI.dto.todayplan;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * API 응답으로 일별 일정 상세 정보를 제공.
 */
@Getter
@Setter
@Builder
public class TodayPlanRequest {
    private Long plannerNo;
    private Integer todayNo;
    private Integer todayTypeCode;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String placeName;
    private String placeRef;
    private String memo;
    private Integer budgetAmount;
}
