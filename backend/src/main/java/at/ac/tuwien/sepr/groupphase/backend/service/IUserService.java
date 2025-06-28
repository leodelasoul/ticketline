package at.ac.tuwien.sepr.groupphase.backend.service;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.enums.UserVerificationType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.OnlyAdminException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface IUserService extends UserDetailsService {

    /**
     * Find a user in the context of Spring Security based on the email address.
     * <br>
     * For more information have a look at this tutorial:
     * https://www.baeldung.com/spring-security-authentication-with-a-database
     *
     * @param email the email address
     * @return a Spring Security user
     * @throws UsernameNotFoundException is thrown if the specified user does not exists
     */
    @Override
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;

    /**
     * Find an application user based on the email address.
     *
     * @param email the email address
     * @return a application user
     */
    User findApplicationUserByEmail(String email);

    /**
     * Log in a user.
     *
     * @param userLoginDto login credentials
     * @return the JWT, if successful
     * @throws LockedException         throw if a user is blocked
     * @throws OnlyAdminException      throw if automatic blocking is not possible due to beeing the only admin or no other admin is unblocked
     * @throws BadCredentialsException if any combintation of credentials is wrong
     */
    String login(UserLoginDto userLoginDto) throws LockedException, OnlyAdminException, BadCredentialsException;

    /**
     * block a user by id.
     *
     * @param id the users id
     * @throws OnlyAdminException throw if automatic blocking is not possible due to beeing the only admin or no other admin is unblocked
     */
    void blockUser(Long id) throws OnlyAdminException;


    /**
     * ublock a user by id.
     *
     * @param id the users id
     * @throws NotFoundException if no user is found
     */
    void unblockUser(Long id) throws NotFoundException;

    /**
     * checks if a user with valid JWT is blocked and restrains it from interacting with the system.
     *
     * @param email the users email
     * @return the current block status
     */
    boolean isBlocked(String email) throws NotFoundException;

    /**
     * gets a user by email.
     *
     * @param email user email
     * @return the associated user
     */
    UserDetailDto getByEmail(String email) throws NotFoundException;


    /**
     * updates a user by id.
     *
     * @param userDto user data
     * @return the updated user data
     */
    UserDetailDto update(UserUpdateDto userDto) throws NotFoundException;

    /**
     * gets a user by id.
     *
     * @param id user id
     * @return the associated user
     */
    UserDetailDto getById(Long id) throws NotFoundException;


    /**
     * return all user for admin.
     *
     * @return a list of all users.
     */
    Page<UserListDto> getAllUsers(Pageable pageable);


    Page<UserListDto> search(UserSearchDto searchParams, Pageable pageable);

    /**
     * creates a user by  an admin.
     *
     * @param userCreateDto userData
     * @return the created User
     */
    UserDetailDto createUser(UserCreateDto userCreateDto);

    /**
     * creates a new verification code in verificationcode table and sends a reponse
     * with thw all necessary data for the user to verify via email.
     *
     * @param userCreateDto the user data
     * @return user register data with a verificationcode
     */
    UserRegisterResponseDto createVerificationCode(UserCreateDto userCreateDto);

    /**
     * verifies a code that contains all user data to create or reset password.
     *
     * @param verificationCode a uuid that refernces the verificationcode table
     */
    UserVerificationType verifyUserCode(String verificationCode) throws NotFoundException;

    /**
     * deletes user with given id.
     *
     * @param id an id of User to be deleted
     */
    void deleteUser(long id);

    UserRegisterResponseDto forgotPassword(UserDetailDto user, String frontendUrl);
}
