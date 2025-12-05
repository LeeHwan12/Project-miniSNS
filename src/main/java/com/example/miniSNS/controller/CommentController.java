package com.example.miniSNS.controller;

import com.example.miniSNS.domain.CommentDTO.RequestCommentDTO;
import com.example.miniSNS.domain.CommentDTO.ResponseCommentDTO;
import com.example.miniSNS.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    // 댓글 목록 조회 (비로그인 OK)
    @GetMapping("/post/{postId}")
    public ResponseEntity<List<ResponseCommentDTO>> getComments(
            @PathVariable Long postId,
            Principal principal
    ) {
        String username = (principal != null ? principal.getName() : null);
        List<ResponseCommentDTO> comments = commentService.getComments(postId, username);
        return ResponseEntity.ok(comments);
    }

    // 댓글 작성 (로그인 필수)
    @PostMapping("/post/{postId}")
    public ResponseEntity<ResponseCommentDTO> createComment(
            @RequestBody RequestCommentDTO requestCommentDTO,
            @PathVariable Long postId,
            Principal principal
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = principal.getName();
        ResponseCommentDTO dto  = commentService.createComment(requestCommentDTO, postId, username);
        return ResponseEntity.ok(dto);
    }

    // 댓글 수정 (로그인 + 본인 댓글만)
    @PatchMapping("/{id}")
    public ResponseEntity<ResponseCommentDTO> updateComment(
            @PathVariable Long id,
            @RequestBody RequestCommentDTO requestCommentDTO,
            Principal principal
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = principal.getName();
        ResponseCommentDTO dto = commentService.updateComment(requestCommentDTO, id, username);
        return ResponseEntity.ok(dto);
    }

    // 댓글 삭제 (로그인 + 본인 댓글만)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long id,
            Principal principal
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        commentService.deleteComment(id, principal.getName());
        return ResponseEntity.noContent().build();
    }

    // 댓글 좋아요 토글
    @PatchMapping("/{id}/like")
    public ResponseEntity<ResponseCommentDTO> toggleLike(
            @PathVariable Long id,
            Principal principal
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = principal.getName();
        ResponseCommentDTO dto = commentService.toggleLike(id, username);
        return ResponseEntity.ok(dto);
    }

    // 댓글 싫어요 토글 (나중에 안 쓰면 이 엔드포인트/서비스 같이 삭제하면 됨)
    @PatchMapping("/{id}/hate")
    public ResponseEntity<ResponseCommentDTO> toggleHate(
            @PathVariable Long id,
            Principal principal
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = principal.getName();
        ResponseCommentDTO dto = commentService.toggleHate(id, username);
        return ResponseEntity.ok(dto);
    }
}
