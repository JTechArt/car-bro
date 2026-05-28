package com.carbro.admin.infrastructure.adapter.in;

import com.carbro.admin.application.port.in.AdminChatUseCase;
import com.carbro.chat.domain.model.Chat;
import com.carbro.shared.infrastructure.web.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/chats")
@RequiredArgsConstructor
public class AdminChatController {

    private final AdminChatUseCase adminChatUseCase;

    @GetMapping("/support")
    public ResponseEntity<ApiResponse<List<Chat>>> getSupportChats() {
        return ResponseEntity.ok(ApiResponse.ok(adminChatUseCase.getSupportConversations()));
    }

    @GetMapping("/workers")
    public ResponseEntity<ApiResponse<List<Chat>>> getWorkerChats() {
        return ResponseEntity.ok(ApiResponse.ok(adminChatUseCase.getWorkerConversations()));
    }
}
