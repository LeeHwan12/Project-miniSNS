package com.example.miniSNS.service;

import com.example.miniSNS.domain.postDTO.RequestPostDTO;
import com.example.miniSNS.domain.postDTO.ResponsePostDTO;
import com.example.miniSNS.entity.Favorite;
import com.example.miniSNS.entity.Following;
import com.example.miniSNS.entity.Post;
import com.example.miniSNS.entity.Users;
import com.example.miniSNS.enums.AlarmType;
import com.example.miniSNS.repository.FavoriteRepository;
import com.example.miniSNS.repository.FollowingRepository;
import com.example.miniSNS.repository.PostRepository;
import com.example.miniSNS.repository.UsersRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UsersRepository usersRepository;
    private final FileStorageService fileStorageService;
    private final FavoriteRepository favoriteRepository;
    private final FollowingRepository followingRepository;
    private final AlarmService alarmService;

    // ========================================================================
    // 공통 유틸 메서드
    // ========================================================================

    /**
     * username → Users.id 조회 (없으면 null)
     */
    private Long findUserIdOrNull(String username) {
        if (username == null || username.isBlank()) return null;
        return usersRepository.findByUsername(username)
                .map(Users::getId)
                .orElse(null);
    }

    /**
     * 현재 로그인한 유저 기준으로 liked 계산해서 DTO로 변환
     */
    private ResponsePostDTO toDto(Post post, Long currentUserId) {
        boolean liked = false;
        if (currentUserId != null) {
            liked = favoriteRepository.existsByUser_IdAndPost_Id(currentUserId, post.getId());
        }
        return ResponsePostDTO.of(post, liked);
    }

    // ========================================================================
    // 조회 / 검색 메서드
    // ========================================================================

    /**
     * 전체 게시글 목록
     * - currentUsername 기준으로 각 게시글의 liked 여부 계산
     */
    @Transactional(readOnly = true)
    public Page<ResponsePostDTO> findAllPosts(Pageable pageable, String currentUsername) {
        Long currentUserId = findUserIdOrNull(currentUsername);

        return postRepository.findAll(pageable)
                .map(post -> toDto(post, currentUserId));
    }

    /**
     * 단건 조회
     * - 여기서는 liked 계산이 꼭 필요 없으면 false 로 내려도 됨
     *   (원하면 currentUsername 받아서 liked 계산하도록 오버로드 가능)
     */
    @Transactional(readOnly = true)
    public ResponsePostDTO findPostById(Long id) {
        Post post = postRepository.findWithUserById(id)
                .orElseThrow(() -> new EntityNotFoundException("해당 게시글을 찾을 수 없습니다."));
        return ResponsePostDTO.of(post, false);
    }

    /**
     * title / hashtag / favorite / username 조건 검색
     * - favorite == true && username != null 인 경우: 해당 유저가 좋아요한 글 목록
     * - liked 플래그는 현재 설계상 크게 중요하지 않은 곳에서는 false로 둠
     *   (필요해지면 currentUsername 추가해서 확장 가능)
     */
    @Transactional(readOnly = true)
    public Page<ResponsePostDTO> searchPosts(
            String title,
            String hashtag,
            Boolean favorite,
            String username,   // 검색 조건용(작성자 or 좋아요한 사람)
            Pageable pageable
    ) {
        boolean noCond =
                (title == null || title.isBlank()) &&
                        (hashtag == null || hashtag.isBlank()) &&
                        (username == null || username.isBlank()) &&
                        !Boolean.TRUE.equals(favorite);   // favorite == true 인 경우는 조건으로 인정

        if (noCond) {
            // 이 메서드는 currentUsername 정보가 없으므로 liked = false 로 일괄 처리
            return postRepository.findAll(pageable)
                    .map(post -> ResponsePostDTO.of(post, false));
        }

        // 작성자(username)로 검색
        if (username != null && !username.isBlank() && !Boolean.TRUE.equals(favorite)) {
            if (!usersRepository.existsByUsername(username)) {
                throw new EntityNotFoundException("User not found");
            }
            return postRepository.findAllByUser_Username(username, pageable)
                    .map(post -> ResponsePostDTO.of(post, false));
        }

        // 해시태그 검색
        if (hashtag != null && !hashtag.isBlank()) {
            return postRepository.findAllByHashtag(hashtag, pageable)
                    .map(post -> ResponsePostDTO.of(post, false));
        }

        // 제목 검색
        if (title != null && !title.isBlank()) {
            return postRepository.findAllByTitleContaining(title, pageable)
                    .map(post -> ResponsePostDTO.of(post, false));
        }

        // 내가 좋아요한 글 목록(username 기준)
        if (Boolean.TRUE.equals(favorite)) {
            if (username == null || username.isBlank()) {
                throw new IllegalArgumentException("favorite 검색에는 username이 필요합니다.");
            }

            Users user = usersRepository.findByUsername(username)
                    .orElseThrow(() -> new EntityNotFoundException("User not found"));

            return favoriteRepository.findAllByUser_Id(user.getId(), pageable)
                    // 이 목록은 username 기준으로 가져오므로 "해당 username 입장"에서는 liked = true
                    .map(fav -> ResponsePostDTO.of(fav.getPost(), true));
        }

        // 이론상 도달 X
        return postRepository.findAll(pageable)
                .map(post -> ResponsePostDTO.of(post, false));
    }

    /**
     * 특정 username의 작성 글 목록
     */
    @Transactional(readOnly = true)
    public Page<ResponsePostDTO> findAllByUser_Username(Pageable pageable, String username) {
        Optional<Users> user = usersRepository.findByUsername(username);
        Long userId = user.map(Users::getId)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        // 이 목록은 "해당 유저가 작성한 글"이므로,
        // 목록을 보는 사람이 누군지(currentUsername)를 모르면 liked=false 로 두는 것이 안전.
        return postRepository.findAllByUser_Id(userId, pageable)
                .map(post -> ResponsePostDTO.of(post, false));
    }

    /**
     * 특정 userId의 작성 글 목록
     */
    @Transactional(readOnly = true)
    public Page<ResponsePostDTO> findAllByUserId(Long userId, Pageable pageable) {
        // 유저 존재 여부 체크 (선택)
        if (!usersRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found");
        }

        return postRepository.findAllByUser_Id(userId, pageable)
                .map(post -> ResponsePostDTO.of(post, false));
    }

    // ========================================================================
    // 생성 / 수정 / 삭제 메서드
    // ========================================================================

    @Transactional
    public ResponsePostDTO createPostWithImage(
            RequestPostDTO dto,
            MultipartFile image,
            String username
    ) {
        Users user = usersRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("유저를 찾을 수 없습니다."));

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = fileStorageService.save(image); // "/uploads/..." 같은 경로를 리턴한다고 가정
        }

        Post post = Post.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .hashtag(dto.getHashtag())
                .image(imageUrl)
                .user(user)
                .created(LocalDateTime.now())
                .updated(LocalDateTime.now())
                .build();

        Post saved = postRepository.save(post);

        // 팔로워에게 새 글 알림
        notifyFollowersOnNewPost(user, saved);

        // 방금 생성한 글은 아직 좋아요 안 눌렀다고 가정 → liked = false
        return ResponsePostDTO.of(saved, false);
    }

    @Transactional
    public ResponsePostDTO updatePostWithImage(
            RequestPostDTO dto,
            Long id,
            Users user,
            MultipartFile image
    ) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("게시글을 찾을 수 없습니다."));

        if (!post.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("이 게시글을 수정할 권한이 없습니다.");
        }

        // 텍스트 필드 수정
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setHashtag(dto.getHashtag());

        // 이미지 새로 올라왔으면 교체
        if (image != null && !image.isEmpty()) {
            String savedPath = fileStorageService.save(image);
            post.setImage(savedPath);
        }

        // 작성자가 자기 글을 수정했다고 해서 liked가 바뀌지는 않음
        boolean liked = favoriteRepository.existsByUser_IdAndPost_Id(user.getId(), post.getId());

        return ResponsePostDTO.of(post, liked);
    }

    @Transactional
    public void deletePost(Long id, Users users) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Post not found"));

        if (!post.getUser().getId().equals(users.getId())) {
            throw new AccessDeniedException("You do not have permission to delete this post");
        }

        // 필요하면 먼저 Favorite 삭제(연관관계에 cascade 설정 안 했을 경우)
        favoriteRepository.deleteAllByPost_Id(id);

        postRepository.delete(post);
    }

    // ========================================================================
    // 좋아요(즐겨찾기) 관련 메서드
    // ========================================================================

    @Transactional
    public ResponsePostDTO toggleFavorite(Long postId, String username) {

        Users user = usersRepository.findByUsername(username)
                .orElseThrow(() -> new EntityNotFoundException("유저를 찾을 수 없습니다."));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("게시글을 찾을 수 없습니다."));

        Long userId = user.getId();

        boolean exists = favoriteRepository.existsByUser_IdAndPost_Id(userId, postId);

        if (exists) {
            // 이미 좋아요 → 취소
            favoriteRepository.deleteByUser_IdAndPost_Id(userId, postId);

        } else {
            // 아직 없음 → 추가
            Favorite favorite = Favorite.builder()
                    .user(user)
                    .post(post)
                    .build();
            favoriteRepository.save(favorite);

            // 좋아요 알림 (본인 글은 제외)
            Users postOwner = post.getUser();
            if (!postOwner.getId().equals(user.getId())) {
                alarmService.createAlarm(
                        postOwner,                // 알림 받는 사람: 글 작성자
                        user,                     // 보낸 사람: 좋아요 누른 사람
                        AlarmType.LIKED,          // LIKED 타입
                        buildLikedAlarmMessage(user, post),
                        "/post/" + post.getId(),  // 클릭 시 이동할 경로
                        post.getId(),             // targetPostId
                        null,                     // targetCommentId
                        null                      // targetMessageId
                );
            }
        }

        // 좋아요 개수 재계산
        int count = favoriteRepository.countByPost_Id(postId);
        post.setLikeCount(count);

        // 토글 이후 상태 기준 liked 값
        boolean likedNow = !exists;

        return ResponsePostDTO.of(post, likedNow);
    }

    // ========================================================================
    // 알림 관련 유틸 메서드
    // ========================================================================

    /**
     * 글 작성 시 팔로워들에게 알림 발송
     */
    private void notifyFollowersOnNewPost(Users writer, Post post) {
        // Following 엔티티: follower(팔로우 하는 사람), following(팔로우 당하는 사람)
        // → writer를 팔로우하는 사람 목록: following_id = writer.id 인 레코드들
        var followerList = followingRepository.findByFollowing_Id(writer.getId());

        if (followerList == null || followerList.isEmpty()) {
            return; // 팔로워 없으면 아무것도 안 함
        }

        String message = buildPostedAlarmMessage(writer, post);

        for (Following follow : followerList) {
            Users receiver = follow.getFollower(); // 실제 알림 받을 사람

            // 혹시나 방어적으로 체크 (정상이라면 writer와 receiver는 절대 같지 않음)
            if (receiver == null || receiver.getId().equals(writer.getId())) {
                continue;
            }

            alarmService.createAlarm(
                    receiver,                 // 알림 받는 유저
                    writer,                   // 글 작성자
                    AlarmType.POSTED,         // POSTED 타입
                    message,                  // 알림 문구
                    "/post/" + post.getId(),  // 클릭 시 이동 경로
                    post.getId(),             // targetPostId
                    null,                     // targetCommentId
                    null                      // targetMessageId
            );
        }
    }

    /**
     * 새 글 알림 문구
     */
    private String buildPostedAlarmMessage(Users writer, Post post) {
        String name = writer.getNickname() != null
                ? writer.getNickname()
                : writer.getUsername();

        // 제목 포함/미포함은 취향대로
        if (post.getTitle() != null && !post.getTitle().isBlank()) {
            return name + " 님이 새 게시글을 올렸습니다: " + post.getTitle();
        }
        return name + " 님이 새 게시글을 올렸습니다.";
    }

    /**
     * 좋아요 알림 문구
     */
    private String buildLikedAlarmMessage(Users liker, Post post) {
        String name = liker.getNickname() != null
                ? liker.getNickname()
                : liker.getUsername();

        if (post.getTitle() != null && !post.getTitle().isBlank()) {
            return name + " 님이 회원님의 게시글 \"" + post.getTitle() + "\" 에 좋아요를 눌렀습니다.";
        }
        return name + " 님이 회원님의 게시글에 좋아요를 눌렀습니다.";
    }
}
