package ru.ignatab.bcs.mapper;


import org.mapstruct.Mapper;
import ru.ignatab.bcs.dto.UserDto;
import ru.ignatab.bcs.model.entity.User;

/**
 * Маппер для преобразования сущности {@link User} в DTO {@link UserDto}.
 * <p>
 * Используется для вывода информации о пользователе на клиентскую часть.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto userToDto(User user);


}

