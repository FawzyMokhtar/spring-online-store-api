package com.fm.onlinestore.users.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.fm.onlinestore.users.dtos.RegisterUserRequest;
import com.fm.onlinestore.users.dtos.UserDto;
import com.fm.onlinestore.users.entities.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "addresses", ignore = true)
    @Mapping(target = "favoriteProducts", ignore = true)
    User toEntity(RegisterUserRequest request);
}
