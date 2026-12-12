package sw.skuniv.travelplanner.chat.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sw.skuniv.travelplanner.chat.dto.ChatRequestDTO;
import sw.skuniv.travelplanner.chat.dto.ChatResponseDTO;
import sw.skuniv.travelplanner.planner.dto.PlannerResponse;
import sw.skuniv.travelplanner.security.jwt.JwtUtil;
import sw.skuniv.travelplanner.chat.service.TravelChatService;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class TravelChatController {

    private final TravelChatService travelChatService;
    private final JwtUtil jwtUtil;

    /**
     * 🔹 AI 여행 채팅 (기존 /travel) – 그대로 유지
     */
    @PostMapping("/travel")
    public ResponseEntity<?> chat(
            @RequestHeader("Authorization") String token,
            @RequestBody ChatRequestDTO request
    ) {
        String jwtToken = token.startsWith("Bearer ") ? token.substring(7) : token;

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String userEmail = jwtUtil.getUserEmail(jwtToken);

        // ChatMemory 키로 쓸 userId 세팅 (이메일 그대로 사용)
        request.setUserId(userEmail);

        ChatResponseDTO response = travelChatService.chat(request);
        return ResponseEntity.ok(response);
    }

    /**
     * 🔹 AI 추천 일정 자동 저장 (/auto-plan)
     * - 프론트에서 places 안 보내도 됨
     * - 백엔드가 GPT 다시 호출해서 places 받고, Planner + TodayPlan 저장
     */
    @PostMapping("/auto-plan")
    public ResponseEntity<PlannerResponse> autoPlan(
            @RequestHeader("Authorization") String token,
            @RequestBody ChatRequestDTO request
    ) {
        String jwtToken = token.startsWith("Bearer ") ? token.substring(7) : token;

        if (!jwtUtil.validateToken(jwtToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String userEmail = jwtUtil.getUserEmail(jwtToken);

        // ChatMemory용 userId 세팅
        request.setUserId(userEmail);

        // 🔹 서비스에서 Planner + TodayPlan까지 생성하고
        //    그 결과를 PlannerResponse로 돌려받음
        PlannerResponse plannerResponse = travelChatService.autoPlan(request, userEmail);

        // 🔹 그걸 그대로 클라이언트에게 내려줌
        return ResponseEntity.ok(plannerResponse);
    }
}