package com.yyx.advisor;

import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

public class MySimpleLoggerAdvisor implements CallAdvisor, StreamAdvisor {

    /**
     * 调用链中call的拦截器
     * @param chatClientRequest
     * @param callAdvisorChain
     * @return
     */
    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        System.out.println("request: " + chatClientRequest);
        ChatClientResponse response = callAdvisorChain.nextCall(chatClientRequest);
        System.out.println("response: " + response);
        return response;
    }

    /**
     * 调用链中stream的拦截器
     * @param chatClientRequest
     * @param streamAdvisorChain
     * @return
     */
    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain) {
        System.out.println("request: " + chatClientRequest);
        return streamAdvisorChain
                .nextStream(chatClientRequest)
                .doOnNext(responce -> System.out.println("responce: " + responce));}

    @Override
    public String getName() {
        return "简单日志advisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
