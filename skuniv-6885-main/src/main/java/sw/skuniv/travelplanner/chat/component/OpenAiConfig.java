package sw.skuniv.travelplanner.chat.component;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAiConfig {

    @Bean
    public OpenAIClient openAIClient(@org.springframework.beans.factory.annotation.Value("${openai.api-key}") String apiKey) {
        // 환경변수 OPENAI_API_KEY 사용
        // (IntelliJ / OS 환경변수에 OPENAI_API_KEY 설정하면 됨)
        return OpenAIOkHttpClient.builder()
                .fromEnv().apiKey(apiKey)   // OPENAI_API_KEY, OPENAI_ORG_ID, OPENAI_PROJECT_ID 등 자동 인식
                .build();
    }
}
