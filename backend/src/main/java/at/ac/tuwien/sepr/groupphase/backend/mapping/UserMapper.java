package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserListDto toUserListDto(User userEntity) {
        return new UserListDto(
            userEntity.getId(),
            userEntity.getFirstName() + " " + userEntity.getLastName(),
            userEntity.getEmail(),
            userEntity.getDateOfBirth(),
            userEntity.isBlocked(),
            userEntity.isAdmin()
        );
    }

    public UserDetailDto toUserDetailDto(User userEntity) {
        return new UserDetailDto(
            userEntity.getId(),
            userEntity.getFirstName(),
            userEntity.getLastName(),
            userEntity.getEmail(),
            userEntity.getDateOfBirth(),
            userEntity.isBlocked(),
            userEntity.isAdmin()
        );
    }

    public UserRegisterDto toUserRegisterDto(UserCreateDto userDto, String verificationCode) {
        return new UserRegisterDto(
            userDto.getFirstName(),
            userDto.getLastName(),
            userDto.getEmail(),
            verificationCode
        );
    }

    public User toUserEntity(UserCreateDto userDto) {
        return new User(
            userDto.getEmail(),
            userDto.getPassword(),
            userDto.getAdmin(),
            userDto.getFirstName(),
            userDto.getLastName(),
            userDto.getDateOfBirth(),
            userDto.getBlocked()
        );

    }
}
