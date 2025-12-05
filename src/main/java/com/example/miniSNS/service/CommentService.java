package com.example.miniSNS.service;

import com.example.miniSNS.domain.CommentDTO.RequestCommentDTO;
import com.example.miniSNS.domain.CommentDTO.ResponseCommentDTO;
import com.example.miniSNS.entity.*;
import com.example.miniSNS.enums.AlarmType;
import com.example.miniSNS.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UsersRepository usersRepository;
    private final LikeCommentRepository likeCommentRepository;
    private final HateCommentRepository hateCommentRepository;
    private final AlarmService alarmService;

    // ========================================================================
    // 공통 유틸
    // ========================================================================

    /** 유틸: username → Users 조회 */
    private Users findUser(String username) {
        return usersRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("유저를 찾을 수 없습니다."));
    }

    /** 유틸: DTO 변환 (현재 로그인 유저 기준 liked/hated 계산) */
    private ResponseCommentDTO toDto(Comment comment, Long currentUserId) {
        boolean liked = false;
        boolean hated = false;

        if (currentUserId != null) {
            Long commentId = comment.getId();
            liked = likeCommentRepository.existsByUser_IdAndComment_Id(currentUserId, commentId);
            hated = hateCommentRepository.existsByUser_IdAndComment_Id(currentUserId, commentId);
        }

        return ResponseCommentDTO.of(
                comment,
                liked,
                hated,
                comment.getLikeCount(),
                comment.getHateCount()
        );
    }

    // ========================================================================
    // 생성 / 수정 / 삭제
    // ========================================================================

    // ===== 생성 =====
    @Transactional
    public ResponseCommentDTO createComment(RequestCommentDTO dto, Long postId, String username) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("게시글을 찾을 수 없습니다."));

        Users user = findUser(username);

        Comment comment = commentRepository.save(dto.toEntity(post, user));

        // 🔔 내 글에 다른 사람이 댓글 달았을 때 알림
        Users postOwner = post.getUser();
        if (!postOwner.getId().equals(user.getId())) {
            alarmService.createAlarm(
                    postOwner,          // receiver: 게시글 작성자
                    user,               // sender: 댓글 단 사람
                    AlarmType.COMMENT,  // 알림 타입
                    buildCommentMessage(user, post),  // 알림 문구
                    "/post/" + post.getId(),          // 클릭 시 이동 경로
                    post.getId(),                     // targetPostId
                    comment.getId(),                  // targetCommentId
                    null                              // targetMessageId
            );
        }

        // 새 댓글은 좋아요/싫어요 X, 카운트 0
        return ResponseCommentDTO.of(
                comment,
                false,
                false,
                comment.getLikeCount(),
                comment.getHateCount()
        );
    }

    // ===== 수정 =====
    @Transactional
    public ResponseCommentDTO updateComment(RequestCommentDTO dto, Long id, String username) {
        Users user = findUser(username);

        // 내가 쓴 댓글만 수정 가능
        Comment comment = commentRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new AccessDeniedException("댓글 수정 권한이 없습니다."));

        comment.updateComment(dto.getContent());

        boolean liked = likeCommentRepository.existsByUser_IdAndComment_Id(user.getId(), comment.getId());
        boolean hated = hateCommentRepository.existsByUser_IdAndComment_Id(user.getId(), comment.getId());

        return ResponseCommentDTO.of(
                comment,
                liked,
                hated,
                comment.getLikeCount(),
                comment.getHateCount()
        );
    }

    // ===== 삭제 =====
    @Transactional
    public void deleteComment(Long id, String username) {
        Users user = findUser(username);

        Comment comment = commentRepository.findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new AccessDeniedException("댓글 삭제 권한이 없습니다."));

        // 필요하다면 먼저 like/hate 레코드 삭제 (deleteByComment_Id 메서드가 레포지토리에 있어야 함)
        likeCommentRepository.deleteByComment_Id(comment.getId());
        hateCommentRepository.deleteByComment_Id(comment.getId());

        commentRepository.delete(comment);
    }

    // ========================================================================
    // 조회
    // ========================================================================

    // ===== 댓글 목록 조회 =====
    @Transactional(readOnly = true)
    public List<ResponseCommentDTO> getComments(Long postId, String currentUsername) {

        Long currentUserId =
                (currentUsername != null && !currentUsername.isBlank())
                        ? usersRepository.findByUsername(currentUsername)
                        .map(Users::getId)
                        .orElse(null)
                        : null;

        final Long uid = currentUserId; // effectively final

        return commentRepository.findByPost_IdOrderByCreatedAsc(postId).stream()
                .map(c -> toDto(c, uid))
                .toList();
    }

    // ========================================================================
    // 좋아요 / 싫어요 토글
    // ========================================================================

    // ===== 댓글 좋아요 토글 =====
    @Transactional
    public ResponseCommentDTO toggleLike(Long commentId, String username) {
        Users user = findUser(username);
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("해당 댓글을 찾을 수 없습니다."));

        if (comment.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("본인 댓글에는 좋아요를 누를 수 없습니다.");
        }

        Long userId = user.getId();

        boolean alreadyLiked = likeCommentRepository.existsByUser_IdAndComment_Id(userId, commentId);
        boolean alreadyHated = hateCommentRepository.existsByUser_IdAndComment_Id(userId, commentId);

        // 이미 좋아요 → 좋아요 취소
        if (alreadyLiked) {
            likeCommentRepository.deleteByUser_IdAndComment_Id(userId, commentId);

        } else {
            // 좋아요 추가
            LikeComment like = LikeComment.builder()
                    .user(user)
                    .comment(comment)
                    .build();
            likeCommentRepository.save(like);

            // 만약 싫어요가 찍혀있으면 제거
            if (alreadyHated) {
                hateCommentRepository.deleteByUser_IdAndComment_Id(userId, commentId);
            }

            // 🔔 새로 좋아요 눌렀을 때만 댓글 작성자에게 알림
            Users commentOwner = comment.getUser();
            alarmService.createAlarm(
                    commentOwner,                     // 알림 받는 사람: 댓글 작성자
                    user,                             // 보낸 사람: 좋아요 누른 사람
                    AlarmType.LIKED,                  // LIKED 타입 재사용
                    buildCommentLikedMessage(user, comment),
                    "/post/" + comment.getPost().getId(),  // 해당 댓글이 달린 게시글로 이동
                    comment.getPost().getId(),        // targetPostId
                    comment.getId(),                  // targetCommentId
                    null                              // targetMessageId
            );
        }

        // 카운트 재계산
        int likeCount = likeCommentRepository.countByComment_Id(commentId);
        int hateCount = hateCommentRepository.countByComment_Id(commentId);
        comment.setLikeCount(likeCount);
        comment.setHateCount(hateCount);

        boolean likedNow = !alreadyLiked;
        boolean hatedNow = !alreadyLiked && alreadyHated ? false : alreadyHated; // 좋아요 누르면 싫어요 해제

        return ResponseCommentDTO.of(
                comment,
                likedNow,
                hatedNow,
                likeCount,
                hateCount
        );
    }

    // ===== 댓글 싫어요 토글 =====
    @Transactional
    public ResponseCommentDTO toggleHate(Long commentId, String username) {
        Users user = findUser(username);
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("해당 댓글을 찾을 수 없습니다."));

        if (comment.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("본인 댓글에는 싫어요를 누를 수 없습니다.");
        }

        Long userId = user.getId();

        boolean alreadyHated = hateCommentRepository.existsByUser_IdAndComment_Id(userId, commentId);
        boolean alreadyLiked = likeCommentRepository.existsByUser_IdAndComment_Id(userId, commentId);

        // 이미 싫어요 → 싫어요 취소
        if (alreadyHated) {
            hateCommentRepository.deleteByUser_IdAndComment_Id(userId, commentId);
        } else {
            // 싫어요 추가
            HateComment hate = HateComment.builder()
                    .user(user)
                    .comment(comment)
                    .build();
            hateCommentRepository.save(hate);

            // 만약 좋아요가 찍혀있으면 제거
            if (alreadyLiked) {
                likeCommentRepository.deleteByUser_IdAndComment_Id(userId, commentId);
            }
        }

        // 카운트 재계산
        int likeCount = likeCommentRepository.countByComment_Id(commentId);
        int hateCount = hateCommentRepository.countByComment_Id(commentId);
        comment.setLikeCount(likeCount);
        comment.setHateCount(hateCount);

        boolean hatedNow = !alreadyHated;
        boolean likedNow = !alreadyHated && alreadyLiked ? false : alreadyLiked;

        return ResponseCommentDTO.of(
                comment,
                likedNow,
                hatedNow,
                likeCount,
                hateCount
        );
    }

    // ========================================================================
    // 알림 메시지 유틸
    // ========================================================================

    private String buildCommentMessage(Users commenter, Post post) {
        String name = commenter.getNickname() != null
                ? commenter.getNickname()
                : commenter.getUsername();

        return name + " 님이 회원님의 게시글에 댓글을 남겼습니다.";
        // 필요하면 제목도 포함 가능:
        // return name + " 님이 '" + post.getTitle() + "' 글에 댓글을 남겼습니다.";
    }

    private String buildCommentLikedMessage(Users liker, Comment comment) {
        String name = liker.getNickname() != null
                ? liker.getNickname()
                : liker.getUsername();

        Post post = comment.getPost();
        if (post != null && post.getTitle() != null && !post.getTitle().isBlank()) {
            return name + " 님이 회원님의 댓글에 좋아요를 눌렀습니다. (게시글: " + post.getTitle() + ")";
        }
        return name + " 님이 회원님의 댓글에 좋아요를 눌렀습니다.";
    }
}
