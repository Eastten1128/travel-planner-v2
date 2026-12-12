package sw.skuniv.travelplanner.chat.service;

import sw.skuniv.travelplanner.todayplan.service.TodayPlanService;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.openai.client.OpenAIClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sw.skuniv.travelplanner.chat.dto.ChatRequestDTO;
import sw.skuniv.travelplanner.chat.dto.ChatResponseDTO;
import sw.skuniv.travelplanner.chat.dto.PlaceDTO;
import sw.skuniv.travelplanner.planner.dto.PlannerResponse;
import sw.skuniv.travelplanner.todayplan.dto.TodayPlanRequest;
import sw.skuniv.travelplanner.planner.entity.Planner;
import sw.skuniv.travelplanner.user.entity.User;
import sw.skuniv.travelplanner.planner.repository.PlannerRepository;
import sw.skuniv.travelplanner.user.repository.UserRepository;
import sw.skuniv.travelplanner.chat.component.ChatMemory;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TravelChatService {

    private final OpenAIClient openAIClient;
    private final ChatMemory chatMemory;
    private final ObjectMapper objectMapper;

    private final UserRepository userRepository;
    private final PlannerRepository plannerRepository;

    // ✅ 새로 주입
    private final TodayPlanService todayPlanService;

    /**
     * 🔹 일반 채팅 (/travel)
     */
    public ChatResponseDTO chat(ChatRequestDTO request) {
        String userKey = request.getUserId();  // 이메일 그대로 사용 (null이면 "null"키로 묶임)

        ChatCompletionCreateParams.Builder builder = chatMemory.get(userKey);

        // 이번 유저 메시지 추가
        builder.addUserMessage(request.getMessage());

        ChatCompletionCreateParams params = builder.build();

        // GPT 호출
        ChatCompletion completion =
                openAIClient.chat().completions().create(params);

        String assistantText = completion.choices()
                .get(0)
                .message()
                .content()
                .orElse("");

        // assistant 메시지들도 메모리에 추가(대화 맥락 유지)
        completion.choices().stream()
                .map(ChatCompletion.Choice::message)
                .forEach(builder::addMessage);

        // JSON 파싱
        ChatResponseDTO parsed;
        try {
            parsed = objectMapper.readValue(assistantText, ChatResponseDTO.class);
        } catch (Exception e) {
            // JSON이 아니면 그냥 말문만 채워줌
            parsed = new ChatResponseDTO();
            parsed.setSpeech(assistantText);
            parsed.setPlaces(Collections.emptyList());
        }

        return parsed;
    }

    /**
     * 🔹 AI 추천 일정 자동 저장 (/auto-plan)
     */
    @Transactional
    public PlannerResponse autoPlan(ChatRequestDTO request, String userEmail) {

        // 1) GPT 호출해서 추천 장소 JSON 받기
        ChatResponseDTO aiResult = chat(request);
        List<PlaceDTO> places = aiResult.getPlaces();

        if (places == null || places.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "AI 추천 장소가 없습니다. 질문을 더 구체적으로 작성해 주세요."
            );
        }

        // 2) 유저 조회
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + userEmail
                ));

        // 3) 기본 1박 2일 플래너 생성
        LocalDate start = LocalDate.now().plusDays(1);
        LocalDate end = start.plusDays(1);

        Planner planner = Planner.builder()
                .user(user)
                .plannerStartday(start)
                .plannerEndday(end)
                .plannerTitle(start + " AI 추천 여행 (" + user.getName() + ")")
                .build();

        Planner savedPlanner = plannerRepository.save(planner);

        // 4) TodayPlan 생성 (todayNo = 1,2,3,...)
        int todayNo = 1;

        for (PlaceDTO place : places) {
            TodayPlanRequest todayReq = TodayPlanRequest.builder()
                    .plannerNo(savedPlanner.getPlannerNo())
                    .todayNo(todayNo++)          // ✅ 여기 필수
                    .todayTypeCode(null)
                    .startAt(null)
                    .endAt(null)
                    .placeName(place.getName())
                    .placeRef(place.getAddress())
                    .memo(place.getReason())
                    .budgetAmount(0)
                    .build();

            todayPlanService.createTodayPlan(todayReq);
        }

        // 5) DTO로 변환해서 반환
        return PlannerResponse.builder()
                .plannerNo(savedPlanner.getPlannerNo())
                .userid(savedPlanner.getUser().getId())
                .plannerStartDate(savedPlanner.getPlannerStartday())
                .plannerEndDate(savedPlanner.getPlannerEndday())
                .plannerTitle(savedPlanner.getPlannerTitle())
                .build();
    }
}