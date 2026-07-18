package com.ruoyi.demospringai.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/llm")
@RequiredArgsConstructor
public class MemoryController {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    @GetMapping(value = "/ask", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(String content,
                                   @RequestParam(defaultValue = "qwen3:4b", value = "model") String model,
                                   @RequestParam("sessionId") String sessionId
    ) {
        return chatClient.prompt()
                .user(content)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId))
                .stream()
                .content();
    }

    @PostMapping("/add")
    public String add(@RequestBody List<String> contents){
        ArrayList<Document> documents = new ArrayList<>();

        for (String content : contents){
            Document document = new Document(content);
            documents.add(document);
        }

        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter(400,350,5,10000,true,List.of('.','?','!','\n'));
        List<Document> documents1 = tokenTextSplitter.apply(documents);

        System.out.println(documents.size());
        System.out.println(documents1.size());

        vectorStore.add(documents1);
        return "添加成功";
    }

}