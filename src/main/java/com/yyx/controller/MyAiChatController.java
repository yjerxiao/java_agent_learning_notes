package com.yyx.controller;

import com.yyx.tools.CurrentDateTimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
public class MyAiChatController {
    @Autowired
    private ChatClient chatClient;

    @Autowired
    private ChatClient chatClient1;

    @Autowired
    private CurrentDateTimeTools currentDateTimeTools;

    /**
     * callLearning
     * @param question
     * @return
     */
    @RequestMapping("/ai")
    public String ai(String question){
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    /**
     * tool
     * @param question
     * @return
     */
    @RequestMapping("/aiTool")
    public String aiTool(String question){
        return chatClient.prompt()
                .user(question)
                .tools(currentDateTimeTools)
                .advisors(SessionAdvisors.session("session1"))
                .call()
                .content();
    }

    /**
     * streamLearning
     * @param question
     * @return
     */
    @RequestMapping(value = "/ai2", produces = "text/event-stream;charset=UTF-8")
    public Flux<String> ai2(String question){
        return chatClient.prompt()
                .user(question)
                .stream()
                .content();

    }

    /**
     * promtAndSystem
     * @param topic
     * @return
     */
    @RequestMapping(value = "/ask", produces = "text/html;chhtmlarset=UTF-8")
    public Flux<String> ask(String topic){
        PromptTemplate promptTemplate = new PromptTemplate("介绍一下{topic}?");
        Prompt prompt = promptTemplate.create(Map.of("topic", topic));
        return chatClient.prompt(prompt)
                .system("你是一个专业的书评助手")
                .user(u ->u.text("请给我返回三本关于{topic}的书名，只返回书名就行").param("topic", topic))
                .stream()
                .content();
    }

    /**
     * advisorAndDefaultSystem
     * @param question
     * @return
     */
    @RequestMapping(value = "/ask2", produces = "text/html;charset=UTF-8")
    public Flux<String> ask2(String question){
        return chatClient1.prompt()
                .user(question)
                .stream()
                .content();

    }

    /**
     * structuredResponse
     * @param topic
     * @return
     */
    @RequestMapping(value = "/ask3")
    public String ask3(String topic){
        PromptTemplate promptTemplate = new PromptTemplate("介绍一下{topic}?");
        Prompt prompt = promptTemplate.create(Map.of("topic", topic));
        TopicBook topicBook = chatClient.prompt(prompt)
                .system("你是一个专业的书评助手")
                .user(u ->u.text("请给我返回三本关于{topic}的书名，只返回书名就行").param("topic", topic))
                .call()
                .entity(TopicBook.class);
        System.out.println(topicBook);
        return "ok";

    }

    /**
     * sessionMemory
     * @param question
     * @return
     */
    @RequestMapping(value = "/askPlus")
    public String askPlus(String question){
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session("session1"))
                .call()
                .content();
    }


    public record  TopicBook(
            String topic,
            List<String> books
    ){}

}
