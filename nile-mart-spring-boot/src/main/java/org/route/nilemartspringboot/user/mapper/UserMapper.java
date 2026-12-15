package org.route.nilemartspringboot.user.mapper;

import org.mapstruct.Mapper;
import org.route.nilemartspringboot.user.dto.UserResponse;
import org.route.nilemartspringboot.user.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toUserResponse(User user);
}
