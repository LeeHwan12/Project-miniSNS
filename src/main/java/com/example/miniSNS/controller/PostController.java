package com.example.miniSNS.controller;

import com.example.miniSNS.domain.postDTO.RequestPostDTO;
import com.example.miniSNS.domain.postDTO.ResponsePostDTO;
import com.example.miniSNS.entity.Users;
import com.example.miniSNS.service.PostService;
import com.example.miniSNS.service.UsersService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final UsersService usersService;

    // 전체 목록
    @GetMapping
    public ResponseEntity<Page<ResponsePostDTO>> getAllPosts(
            @PageableDefault(size = 10, sort = "created", direction = Sort.Direction.DESC)
            Pageable pageable,
            Principal principal
    ) {
        String username = (principal != null ? principal.getName() : null);
        Page<ResponsePostDTO> posts = postService.findAllPosts(pageable, username);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponsePostDTO> getPostById(@PathVariable Long id) {
        ResponsePostDTO dto = postService.findPostById(id);
        return ResponseEntity.ok(dto);
    }

    // 통합 검색
    @GetMapping("/search")
    public ResponseEntity<Page<ResponsePostDTO>> searchPosts(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String hashtag,
            @RequestParam(required = false) Boolean favorite,
            @RequestParam(required = false) String username,
            @PageableDefault(size = 10, sort = "created", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<ResponsePostDTO> posts = postService.searchPosts(title, hashtag, favorite, username, pageable);
        return ResponseEntity.ok(posts);
    }

    // 생성 (multipart + RequestPostDTO 사용)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponsePostDTO> createPost(
            @Valid @ModelAttribute RequestPostDTO postDTO,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Principal principal
    ) {
        String username = principal.getName();
        ResponsePostDTO dto = postService.createPostWithImage(postDTO, image, username);
        return ResponseEntity.ok(dto);
    }

    // 수정 (전체 수정, multipart + DTO)
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponsePostDTO> updatePost(
            @PathVariable Long id,
            @Valid @ModelAttribute RequestPostDTO postDTO,
            @RequestPart(value = "image", required = false) MultipartFile image,
            Principal principal
    ) {
        Users user = usersService.findUserByUsername(principal.getName());
        // 🔥 서비스 시그니처와 동일한 순서로 인자 전달
        ResponsePostDTO dto = postService.updatePostWithImage(postDTO, id, user, image);
        return ResponseEntity.ok(dto);
    }

    // 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long id,
            Principal principal
    ) {
        Users user = usersService.findUserByUsername(principal.getName());
        postService.deletePost(id, user);
        return ResponseEntity.noContent().build();
    }

    // 즐겨찾기 토글
    @PatchMapping("/{id}/favorite")
    public ResponseEntity<ResponsePostDTO> toggleFavorite(@PathVariable Long id, Principal principal) {
        String username = principal.getName();              // 로그인한 사람 아이디
        ResponsePostDTO dto = postService.toggleFavorite(id, username);
        return ResponseEntity.ok(dto);
    }
}
