package com.goodstrade.user.application.service;

import com.goodstrade.common.exception.BusinessException;
import com.goodstrade.common.exception.ErrorCode;
import com.goodstrade.user.application.command.CreateUserCommand;
import com.goodstrade.user.application.dto.UserDto;
import com.goodstrade.user.domain.model.User;
import com.goodstrade.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserApplicationService {

    private final UserRepository userRepository;

    @Transactional
    public UserDto createUser(CreateUserCommand command) {
        User user = User.create(command.getUsername());
        return UserDto.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserDto getUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));
        return UserDto.from(user);
    }
}
