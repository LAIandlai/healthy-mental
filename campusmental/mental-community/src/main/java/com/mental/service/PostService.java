package com.mental.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mental.dto.PostCreateDTO;
import com.mental.entity.Post;
import com.mental.vo.PostDetailVO;
import com.mental.vo.PostVO;

public interface PostService {

    Post createPost(PostCreateDTO dto, Long userId);

    Page<PostVO> listPosts(int page, int size);

    Page<PostVO> listMyPosts(Long userId, int page, int size);

    PostDetailVO getDetail(Long postId);
}
