package co.com.pragma.expensetracker.mapper;

import co.com.pragma.expensetracker.dto.UserRequest;
import co.com.pragma.expensetracker.dto.UserResponse;
import co.com.pragma.expensetracker.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface IUserMapper {

    User toEntity(UserRequest request);

    UserResponse toResponse(User user);

    void updateEntity(UserRequest request, @MappingTarget User user);
}
