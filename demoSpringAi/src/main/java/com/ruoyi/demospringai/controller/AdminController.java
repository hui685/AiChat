package com.ruoyi.demospringai.controller;

import com.ruoyi.demospringai.dto.LoginRequest;
import com.ruoyi.demospringai.dto.LoginResponse;
import com.ruoyi.demospringai.entity.AiDocument;
import com.ruoyi.demospringai.entity.SysAdmin;
import com.ruoyi.demospringai.mapper.AiDocumentMapper;
import com.ruoyi.demospringai.mapper.SysAdminMapper;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final SysAdminMapper sysAdminMapper;
    private final AiDocumentMapper aiDocumentMapper;
    private final VectorStore vectorStore;

    public AdminController(SysAdminMapper sysAdminMapper, AiDocumentMapper aiDocumentMapper, VectorStore vectorStore) {
        this.sysAdminMapper = sysAdminMapper;
        this.aiDocumentMapper = aiDocumentMapper;
        this.vectorStore = vectorStore;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return LoginResponse.error("用户名或密码不能为空");
        }

        SysAdmin admin = sysAdminMapper.selectAdminByUsername(request.getUsername());
        if (admin == null) {
            return LoginResponse.error("管理员不存在");
        }

        if (!request.getPassword().equals(admin.getPassword())) {
            return LoginResponse.error("密码错误");
        }

        if (admin.getStatus() != null && admin.getStatus() == 0) {
            return LoginResponse.error("账号已禁用");
        }

        String ip = getClientIp(httpRequest);
        sysAdminMapper.updateLastLogin(admin.getId(), LocalDateTime.now(), ip);

        LoginResponse response = LoginResponse.success(admin.getId(), admin.getRealName() != null ? admin.getRealName() : admin.getUsername());
        return response;
    }

    @PostMapping("/add-document")
    public Map<String, Object> addDocument(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        
        String content = (String) request.get("content");
        Long adminId = null;
        Object adminIdObj = request.get("adminId");
        if (adminIdObj != null) {
            if (adminIdObj instanceof Number) {
                adminId = ((Number) adminIdObj).longValue();
            } else if (adminIdObj instanceof String) {
                adminId = Long.parseLong((String) adminIdObj);
            }
        }
        String adminName = (String) request.get("adminName");

        if (content == null || content.trim().isEmpty()) {
            result.put("code", 400);
            result.put("message", "文档内容不能为空");
            return result;
        }

        ArrayList<Document> documents = new ArrayList<>();
        documents.add(new Document(content.trim()));

        TokenTextSplitter tokenTextSplitter = new TokenTextSplitter(400, 350, 5, 10000, true, List.of('.', '?', '!', '\n'));
        List<Document> splitDocuments = tokenTextSplitter.apply(documents);

        vectorStore.add(splitDocuments);

        List<String> vectorIdList = splitDocuments.stream()
                .map(doc -> doc.getId())
                .toList();
        String vectorIds = String.join(",", vectorIdList);

        AiDocument aiDocument = new AiDocument();
        aiDocument.setContent(content.trim());
        aiDocument.setSummary(content.trim().length() > 100 ? content.trim().substring(0, 100) + "..." : content.trim());
        aiDocument.setAdminId(adminId);
        aiDocument.setAdminName(adminName);
        aiDocument.setChunkCount(splitDocuments.size());
        aiDocument.setVectorIds(vectorIds);
        aiDocument.setCreateTime(LocalDateTime.now());

        aiDocumentMapper.insertDocument(aiDocument);

        result.put("code", 200);
        result.put("message", "添加成功");
        result.put("data", Map.of(
                "id", aiDocument.getId(),
                "chunkCount", splitDocuments.size()
        ));
        return result;
    }

    @GetMapping("/documents")
    public Map<String, Object> listDocuments() {
        Map<String, Object> result = new HashMap<>();
        List<AiDocument> documents = aiDocumentMapper.selectAllDocuments();
        result.put("code", 200);
        result.put("data", documents);
        return result;
    }

    @DeleteMapping("/document/{id}")
    public Map<String, Object> deleteDocument(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        AiDocument document = aiDocumentMapper.selectDocumentById(id);
        if (document == null) {
            result.put("code", 400);
            result.put("message", "删除失败，文档不存在");
            return result;
        }

        if (document.getVectorIds() != null && !document.getVectorIds().isEmpty()) {
            String[] vectorIdArray = document.getVectorIds().split(",");
            try {
                vectorStore.delete(List.of(vectorIdArray));
            } catch (Exception e) {
                System.err.println("删除ChromaDB向量失败: " + e.getMessage());
            }
        }

        int count = aiDocumentMapper.deleteDocument(id);
        if (count > 0) {
            result.put("code", 200);
            result.put("message", "删除成功");
        } else {
            result.put("code", 400);
            result.put("message", "删除失败");
        }
        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}