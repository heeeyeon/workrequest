package com.heeyeon.workrequest.request;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "依頼", description = "依頼の登録・取得・ステータス変更")
public class WorkRequestController {

    private final WorkRequestService service;

    public WorkRequestController(WorkRequestService service) {
        this.service = service;
    }

    // TODO: ログイン実装時にX-User-Idヘッダーをセッションのユーザーに置き換える
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "依頼を登録する")
    public WorkRequestResponse create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateWorkRequestRequest body) {
        return WorkRequestResponse.from(service.create(userId, body.title(), body.content()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "依頼の詳細を取得する")
    public WorkRequestResponse get(@PathVariable Long id) {
        return WorkRequestResponse.from(service.get(id));
    }

    // TODO: ログイン実装時にX-User-Idヘッダーをセッションのユーザーに置き換える
    @GetMapping
    @Operation(summary = "依頼一覧を取得する")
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
    @Operation(summary = "ステータスを変更する")
    public WorkRequestResponse changeStatus(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest body) {
        return WorkRequestResponse.from(
                service.changeStatus(userId, id, body.status(), body.reason()));
    }
    // TODO: ログイン実装時にX-User-Idヘッダーをセッションのユーザーに置き換える
    @GetMapping("/{id}/histories")
    @Operation(summary = "ステータス変更履歴を取得する")
    public List<RequestStatusHistoryResponse> histories(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return service.histories(userId, id);
    }
}