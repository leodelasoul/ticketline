package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserListDto toUserListDto(User userEntity) {
        return UserListDto.builder()
            .id(userEntity.getId())
            .fullName(userEntity.getFirstName() + " " + userEntity.getLastName())
            .email(userEntity.getEmail())
            .dateOfBirth(userEntity.getDateOfBirth())
            .admin(userEntity.getAdmin())
            .blocked(userEntity.getBlocked())
            .build();
    }

    public UserDetailDto toUserDetailDto(User userEntity) {
        return UserDetailDto.builder()
            .id(userEntity.getId())
            .firstName(userEntity.getFirstName())
            .lastName(userEntity.getLastName())
            .email(userEntity.getEmail())
            .dateOfBirth(userEntity.getDateOfBirth())
            .admin(userEntity.getAdmin())
            .blocked(userEntity.getBlocked())
            .build();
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
        return User.builder()
            .email(userDto.getEmail())
            .password(userDto.getPassword())
            .admin(userDto.getAdmin())
            .blocked(userDto.getBlocked())
            .firstName(userDto.getFirstName())
            .lastName(userDto.getLastName())
            .dateOfBirth(userDto.getDateOfBirth())
            .build();
    }
}
