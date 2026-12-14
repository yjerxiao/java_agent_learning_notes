package com.yyx.controller;

import org.springframework.ai.document.Document;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
public class MyEmbedingController {

    @Autowired
    private OpenAiEmbeddingModel openAiEmbeddingModel;

    @Autowired
    private VectorStore vectorStore;

    @RequestMapping("/embed")
    public String embed() {
        float [] vector = openAiEmbeddingModel.embed("我爱吃蓝莓");
        System.out.println(Arrays.toString(vector));
        return "ok";
    }

    @RequestMapping("/addDocs")
    public String addDocs() {
        List<Document> documents = Arrays.asList(
                new Document("我爱吃蓝莓"),
                new Document("我爱吃香蕉"),
                new Document("我爱吃苹果")
        );
        vectorStore.add(documents);
        return "ok";
    }
}
