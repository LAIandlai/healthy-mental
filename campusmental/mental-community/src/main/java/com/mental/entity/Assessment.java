package com.mental.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("assessment")
public class Assessment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /**
     * SAS / SDS
     */
    private String type;

    private Integer score;

    private String result;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
