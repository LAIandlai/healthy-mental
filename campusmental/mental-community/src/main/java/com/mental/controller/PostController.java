package com.mental.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.dto.PostCreateDTO;
import com.mental.entity.Post;
import com.mental.service.PostService;
import com.mental.vo.PostDetailVO;
import com.mental.vo.PostVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/post")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping("/create")
    public Result<Post> create(@Valid @RequestBody PostCreateDTO dto) {
        Long userId = UserContext.requireUserId();
        return Result.success(postService.createPost(dto, userId));
    }

    @GetMapping("/list")
    public Result<Page<PostVO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(postService.listPosts(page, size));
    }

    @GetMapping("/{postId}")
    public Result<PostDetailVO> detail(@PathVariable Long postId) {
        return Result.success(postService.getDetail(postId));
    }

    @GetMapping("/my/list")
    public Result<Page<PostVO>> myPosts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = UserContext.requireUserId();
        return Result.success(postService.listMyPosts(userId, page, size));
    }
}
