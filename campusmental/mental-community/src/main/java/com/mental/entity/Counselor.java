package com.mental.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("counselor")
public class Counselor {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String name;

    private String title;

    private String avatar;

    private String description;
}
