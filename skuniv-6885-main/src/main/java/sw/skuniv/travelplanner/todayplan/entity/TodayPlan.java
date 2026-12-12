package sw.skuniv.travelplanner.todayplan.entity;

import sw.skuniv.travelplanner.planner.entity.Planner;

import sw.skuniv.travelplanner.placetype.entity.PlaceType;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 특정 플래너에 속한 하루 일정 항목 저장
 */
@Getter
@Setter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "today_plan", uniqueConstraints = {
        @UniqueConstraint(name = "uk_today_plan_planner_day", columnNames = {"planner_no", "today_no"})
})
public class TodayPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "today_plan_id")
    private Long todayPlanId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planner_no", nullable = false)
    private Planner planner;

    @Column(name = "today_no", nullable = false)
    private Integer todayNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "today_type")
    private PlaceType placeType;

    @Column(name = "start_at")
    private LocalDateTime startAt;

    @Column(name = "end_at")
    private LocalDateTime endAt;

    @Column(name = "place_name")
    private String placeName;

    @Column(name = "place_ref")
    private String placeRef;

    @Column(name = "memo", columnDefinition = "TEXT")
    private String memo;

    @Column(name = "budget_amount")
    private Integer budgetAmount;

    /**
     * 일정, 분류, 예산 정보를 받아 일별 일정 엔티티 생성
     * @param planner 일정을 소유하는 플래너
     * @param todayNo 플래너 내에서의 일차 순번
     * @param placeType 활동의 장소 유형 정보
     * @param startAt 일정 시작 시각
     * @param endAt 일정 종료 시각
     * @param placeName 활동 또는 장소명
     * @param placeRef 장소 참조 링크 또는 식별자
     * @param memo 추가 메모 내용
     * @param budgetAmount 배정된 예산 금액
     */
    @Builder
    public TodayPlan(Planner planner, Integer todayNo, PlaceType placeType, LocalDateTime startAt,
                     LocalDateTime endAt, String placeName, String placeRef, String memo, Integer budgetAmount) {
        this.planner = planner;
        this.todayNo = todayNo;
        this.placeType = placeType;
        this.startAt = startAt;
        this.endAt = endAt;
        this.placeName = placeName;
        this.placeRef = placeRef;
        this.memo = memo;
        this.budgetAmount = budgetAmount;
    }

    public void update(Planner planner, Integer todayNo, PlaceType placeType, LocalDateTime startAt,
                       LocalDateTime endAt, String placeName, String placeRef, String memo, Integer budgetAmount) {
        this.planner = planner;
        this.todayNo = todayNo;
        this.placeType = placeType;
        this.startAt = startAt;
        this.endAt = endAt;
        this.placeName = placeName;
        this.placeRef = placeRef;
        this.memo = memo;
        this.budgetAmount = budgetAmount;
    }
}
