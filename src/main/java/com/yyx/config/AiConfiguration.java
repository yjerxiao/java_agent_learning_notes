package com.yyx.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfiguration {

    @Bean
    public SessionService sessionService(){
        return DefaultSessionService.builder()
                .sessionRepository(InMemorySessionRepository.builder().build())
                .build();
    }
/**
     * memory chat client
     * @param model 模型
     * @param sessionService 会话服务
     * @return ChatClient
     */
    @Bean
    public ChatClient chatClient(OpenAiChatModel model, SessionService sessionService){
        return ChatClient
                .builder(model)
                .defaultAdvisors(SessionAdvisors.builder(sessionService)
                        .compaction(new TurnCountTrigger(10), WindowCompactionStrategy.builder().lastTurns(10).build())
                        .build())
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @Bean
    public ChatClient chatClient1(OpenAiChatModel model){
        String defaultSystem = """
        你是一个资深的java后端工程师
        只能回答java后端技术问题，禁止回答其他问题，例如天气等
        回答问题时必须遵循java8的技术规范
        回答问题时先总结问题核心，再给出代码实现方案，最后给出注意事项
        当你不确定问题答案时，直接回答我不确定问题答案即可，禁止胡编乱造
        """;
        return ChatClient
                .builder(model)
                .defaultSystem(defaultSystem)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }
}
