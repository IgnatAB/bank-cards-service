package ru.ignatab.bcs.mapper;


import java.util.List;
import org.mapstruct.Mapper;
import ru.ignatab.bcs.dto.UserCreateDto;
import ru.ignatab.bcs.dto.UserDto;
import ru.ignatab.bcs.model.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto userToDto(User user);

    User toEntity(UserCreateDto dto);

    List<UserDto> toDtoList(List<User> users);
}

