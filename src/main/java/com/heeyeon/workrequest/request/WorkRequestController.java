package com.heeyeon.workrequest.request;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * 依頼API。
 */
@RestController
@RequestMapping("/api/requests")
public class WorkRequestController {

    private final WorkRequestService service;

    public WorkRequestController(WorkRequestService service) {
        this.service = service;
    }

    // TODO: ログイン実装時にX-User-Idヘッダーをセッションのユーザーに置き換える
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkRequestResponse create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateWorkRequestRequest body) {
        return WorkRequestResponse.from(service.create(userId, body.title(), body.content()));
    }

    @GetMapping("/{id}")
    public WorkRequestResponse get(@PathVariable Long id) {
        return WorkRequestResponse.from(service.get(id));
    }
}