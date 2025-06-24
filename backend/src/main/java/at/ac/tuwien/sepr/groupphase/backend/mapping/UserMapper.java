package at.ac.tuwien.sepr.groupphase.backend.mapping;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.entity.VerificationCode;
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

    public UserRegisterResponseDto toUserRegisterDto(UserCreateDto userDto, String verificationCode) {
        return new UserRegisterResponseDto(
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

    public UserCreateDto toUserCreateDto(VerificationCode verificationCodeEntity) {
        return new UserCreateDto(
            verificationCodeEntity.getEmail(),
            verificationCodeEntity.getPassword(),
            verificationCodeEntity.getAdmin(),
            verificationCodeEntity.getFirstName(),
            verificationCodeEntity.getLastName(),
            verificationCodeEntity.getDateOfBirth(),
            verificationCodeEntity.getBlocked()
        );
    }

    public UserUpdateDto toUserUpdateDto(VerificationCode verificationCodeEntity, Long userId) {
        return UserUpdateDto.builder()
            .id(userId)
            .firstName(verificationCodeEntity.getFirstName())
            .lastName(verificationCodeEntity.getLastName())
            .email(verificationCodeEntity.getEmail())
            .dateOfBirth(verificationCodeEntity.getDateOfBirth())
            .password(verificationCodeEntity.getPassword())
            .build();
    }
}
