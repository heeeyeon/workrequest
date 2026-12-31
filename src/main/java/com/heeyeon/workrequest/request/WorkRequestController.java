package com.heeyeon.workrequest.request;

import com.heeyeon.workrequest.auth.AuthController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpSession;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "依頼を登録する")
    public WorkRequestResponse create(
            HttpSession session,
            @Valid @RequestBody CreateWorkRequestRequest body) {
        Long userId = (Long) session.getAttribute(AuthController.SESSION_USER_ID);
        return WorkRequestResponse.from(service.create(userId, body.title(), body.content()));
    }

    @Operation(summary = "依頼の詳細を取得する")
    @GetMapping("/{id}")
    public WorkRequestResponse get(HttpSession session, @PathVariable Long id) {
        Long userId = (Long) session.getAttribute(AuthController.SESSION_USER_ID);
        return WorkRequestResponse.from(service.get(userId, id));
    }

    @GetMapping
    @Operation(summary = "依頼一覧を取得する")
    public PageResponse<WorkRequestResponse> list(
            HttpSession session,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) RequestStatus status,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Long userId = (Long) session.getAttribute(AuthController.SESSION_USER_ID);
        return PageResponse.from(service.list(userId, keyword, status, pageable)
                .map(WorkRequestResponse::from));
    }
    @PatchMapping("/{id}/status")
    @Operation(summary = "ステータスを変更する")
    public WorkRequestResponse changeStatus(
            HttpSession session,
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusRequest body) {
        Long userId = (Long) session.getAttribute(AuthController.SESSION_USER_ID);
        return WorkRequestResponse.from(
                service.changeStatus(userId, id, body.status(), body.reason()));
    }
    @GetMapping("/{id}/histories")
    @Operation(summary = "ステータス変更履歴を取得する")
    public List<RequestStatusHistoryResponse> histories(
            HttpSession session,
            @PathVariable Long id) {
        Long userId = (Long) session.getAttribute(AuthController.SESSION_USER_ID);
        return service.histories(userId, id);
    }
}