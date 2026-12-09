package sw.skuniv.travelplanner.DI.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequestDTO {

    // 🔹 /api/chat/travel 에서 사용
    private String userId;    // 백엔드에서 JWT 이메일을 넣어줌
    private String message;   // 사용자가 채팅창에 입력한 문장

    // 🔹 /api/chat/auto-plan 에서 사용
    //    프론트에서 ChatResponseDTO.places 를 그대로 담아서 보냄
    private List<PlaceDTO> places;
}
