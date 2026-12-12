package sw.skuniv.travelplanner.chat.component;

import com.openai.models.ChatModel;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatMemory {

    // userId 별로 ChatCompletionCreateParams.Builder를 쌓아두는 구조
    private final Map<String, ChatCompletionCreateParams.Builder> conversations = new ConcurrentHashMap<>();

    public ChatCompletionCreateParams.Builder get(String userId) {
        return conversations.computeIfAbsent(userId, k ->
                ChatCompletionCreateParams.builder()
                        .model(ChatModel.GPT_4O_MINI)    // ✅ gpt-4o-mini
                        .maxCompletionTokens(1000L)
                        .addSystemMessage(TravelPrompt.SYSTEM_PROMPT) // 첫 메시지는 system prompt
        );
    }

    public void clear(String userId) {
        conversations.remove(userId);
    }
}
