package com.example.miniSNS.controller;

import com.example.miniSNS.domain.postDTO.ResponsePostDTO;
import com.example.miniSNS.domain.usersDTO.RequestUsersDTO;
import com.example.miniSNS.domain.usersDTO.ResponseUserDTO;
import com.example.miniSNS.domain.usersDTO.UpdateUserDTO;
import com.example.miniSNS.repository.PostRepository;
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
@RequestMapping("/api/my")
@RequiredArgsConstructor
public class MyProfileController {

    private final UsersService usersService;
    private final PostService postService;
    @GetMapping
    public ResponseEntity<ResponseUserDTO> getMyProfile(Principal principal){
        String username = principal.getName();
        ResponseUserDTO dto = usersService.findResponseUserDTOByUsername(username);
        return ResponseEntity.ok(dto);
    }

    @PatchMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<ResponseUserDTO> updateUser(
            @PathVariable Long id,
            @RequestPart("user") @Valid UpdateUserDTO dto,
            @RequestPart(value = "profileImage", required = false) MultipartFile file
    ) {
        ResponseUserDTO updated = usersService.updateUser(id, dto, file);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/posts")
    public ResponseEntity<Page<ResponsePostDTO>> getPosts(Principal principal,
                                                          @PageableDefault(size = 10, sort = "created", direction = Sort.Direction.DESC) Pageable pageable){
        String username = principal.getName();
        Page<ResponsePostDTO> posts = postService.findAllByUser_Username(pageable,username);
        return ResponseEntity.ok(posts);
    }

}
