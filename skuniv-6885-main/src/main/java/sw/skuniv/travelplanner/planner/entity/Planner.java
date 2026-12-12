package sw.skuniv.travelplanner.planner.entity;

import sw.skuniv.travelplanner.user.entity.User;

import sw.skuniv.travelplanner.todayplan.entity.TodayPlan;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 사용자가 보유한 다일정 여행 계획
 */
@Getter
@Setter
@Entity
@Table(name = "planner")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Planner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "planner_no")
    private Long plannerNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "planner_startday", nullable = false)
    private LocalDate plannerStartday;

    @Column(name = "planner_endday", nullable = false)
    private LocalDate plannerEndday;

    @Column(name = "planner_title", nullable = false)
    private String plannerTitle;

    @Builder.Default
    @OneToMany(mappedBy = "planner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TodayPlan> todayPlans = new ArrayList<>();

    /**
     *
     * @param user 플래너를 소유하는 사용자
     * @param plannerStartDay 여행 시작일
     * @param plannerEndDay 여행 종료일
     * @param plannerTitle 플래너 제목
     */
    public Planner(User user, LocalDate plannerStartDay, LocalDate plannerEndDay, String plannerTitle) {
        this.user = user;
        this.plannerStartday = plannerStartDay;
        this.plannerEndday = plannerEndDay;
        this.plannerTitle = plannerTitle;
    }

    /**
     * 전달된 값으로 플래너의 기간과 제목을 갱신
     *
     * @param plannerStartDay 수정할 시작일
     * @param plannerEndDay 수정할 종료일
     * @param plannerTitle 수정할 플래너 제목
     */
    public void update(LocalDate plannerStartDay, LocalDate plannerEndDay, String plannerTitle) {
        this.plannerStartday = plannerStartDay;
        this.plannerEndday = plannerEndDay;
        this.plannerTitle = plannerTitle;
    }
}
