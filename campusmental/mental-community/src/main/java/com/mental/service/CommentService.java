package com.mental.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mental.dto.CommentCreateDTO;
import com.mental.entity.Comment;
import com.mental.vo.CommentVO;

public interface CommentService {

    Comment addComment(CommentCreateDTO dto, Long userId);

    Page<CommentVO> listCommentsByPost(Long postId, int page, int size);
}
