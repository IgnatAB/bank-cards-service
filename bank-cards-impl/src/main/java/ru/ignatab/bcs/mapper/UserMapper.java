package ru.ignatab.bcs.mapper;


import org.mapstruct.Mapper;
import ru.ignatab.bcs.dto.UserDto;
import ru.ignatab.bcs.model.entity.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto userToDto(User user);


}

