package sw.skuniv.travelplanner.DI.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatResponseDTO {
    private String speech;           // 채팅창에 보여줄 문장
    private List<PlaceDTO> places;   // 추천 장소 목록
}
