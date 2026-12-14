package sw.skuniv.travelplanner.todayplan.dto;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

/**
 * 클라이언트가 제출한 일별 일정 정보를 서비스 계층으로 전달.
 */
@Getter
@Builder
public class TodayPlanResponse {
    private final Long todayPlanId;
    private final Long plannerNo;
    private final Integer todayNo;
    private final LocalDate planDate;
    private final String placeName;
    private final String placeRef;
    private final String memo;
    private final Integer budgetAmount;
}