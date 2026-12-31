package com.heeyeon.workrequest.request;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    // TODO: ログイン実装時にX-User-Idヘッダーをセッションのユーザーに置き換える
    @GetMapping
    public PageResponse<WorkRequestResponse> list(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) RequestStatus status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(service.list(userId, keyword, status, pageable)
                .map(WorkRequestResponse::from));
    }
    // TODO: ログイン実装時にX-User-Idヘッダーをセッションのユーザーに置き換える
    @PatchMapping("/{id}/status")
    public WorkRequestResponse changeStatus(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest body) {
        return WorkRequestResponse.from(
                service.changeStatus(userId, id, body.status(), body.reason()));
    }
    // TODO: ログイン実装時にX-User-Idヘッダーをセッションのユーザーに置き換える
    @GetMapping("/{id}/histories")
    public List<RequestStatusHistoryResponse> histories(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return service.histories(userId, id);
    }
}