package com.lavinmq.springbootlavinmq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MessageInfo {
    private Long expectReceiveTime;

    private Long offset;
}
