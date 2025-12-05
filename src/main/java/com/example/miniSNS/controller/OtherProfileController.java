package com.example.miniSNS.controller;

import com.example.miniSNS.domain.postDTO.ResponsePostDTO;
import com.example.miniSNS.domain.usersDTO.ResponseUserDTO;
import com.example.miniSNS.service.PostService;
import com.example.miniSNS.service.UsersService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/profile")
public class OtherProfileController {

    private final UsersService usersService;
    private final PostService postService;
    @GetMapping("/{id}")
    public ResponseEntity<ResponseUserDTO> findResponseUserDTOById(@PathVariable Long id) {
        ResponseUserDTO responseUserDTO = usersService.findResponseUserDTOById(id);
        return ResponseEntity.ok(responseUserDTO);
    }

    @GetMapping("/{id}/posts")
    public ResponseEntity<Page<ResponsePostDTO>> findPostsByUserId(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "created", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        Page<ResponsePostDTO> posts = postService.findAllByUserId(id, pageable);
        return ResponseEntity.ok(posts);
    }
}
