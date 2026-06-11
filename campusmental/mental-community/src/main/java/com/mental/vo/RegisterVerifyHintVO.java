package com.mental.vo;

import lombok.Data;

@Data
public class RegisterVerifyHintVO {

    private Integer remainingAttempts;

    private Integer lockSeconds;
}
