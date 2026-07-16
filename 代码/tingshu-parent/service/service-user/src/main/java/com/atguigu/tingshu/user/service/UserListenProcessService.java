package com.atguigu.tingshu.user.service;

import com.atguigu.tingshu.vo.user.UserListenProcessVo;

import java.math.BigDecimal;

public interface UserListenProcessService {

    BigDecimal getTrackBreakSecond(Long userId, Long trackId);

    void saveOrUpdateListenProcess(Long userId, UserListenProcessVo userListenProcessVo);
}
