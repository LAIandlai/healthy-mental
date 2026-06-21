package com.mental.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FollowVO {

    private Long userId;

    private String nickname;

    private String avatar;

    private LocalDateTime followTime;
}
