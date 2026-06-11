package com.mental.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mental.common.Result;
import com.mental.context.UserContext;
import com.mental.dto.CommentCreateDTO;
import com.mental.entity.Comment;
import com.mental.service.CommentService;
import com.mental.vo.CommentVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/create")
    public Result<Comment> create(@Valid @RequestBody CommentCreateDTO dto) {
        Long userId = UserContext.requireUserId();
        return Result.success(commentService.addComment(dto, userId));
    }

    @GetMapping("/list/{postId}")
    public Result<Page<CommentVO>> list(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(commentService.listCommentsByPost(postId, page, size));
    }
}
