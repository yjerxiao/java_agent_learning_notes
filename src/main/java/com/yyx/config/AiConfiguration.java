package com.yyx.config;

import com.yyx.advisor.MySimpleLoggerAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfiguration {

    @Bean
    public ChatClient chatClient(OpenAiChatModel model){
        return ChatClient
                .builder(model)
//                .defaultAdvisors(new MySimpleLoggerAdvisor())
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
