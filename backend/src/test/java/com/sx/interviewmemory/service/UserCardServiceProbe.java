package com.sx.interviewmemory.service;

import com.sx.interviewmemory.mapper.UserCardMapper;
import com.sx.interviewmemory.model.UserCard;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserCardServiceProbe {
    private final UserCardMapper userCardMapper;

    public UserCardServiceProbe(UserCardMapper userCardMapper) {
        this.userCardMapper = userCardMapper;
    }

    public List<UserCard> listStates() {
        return userCardMapper.selectList(null);
    }
}
