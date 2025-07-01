package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.entity.VerificationCode;
import at.ac.tuwien.sepr.groupphase.backend.enums.UserVerificationType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.OnlyAdminException;
import at.ac.tuwien.sepr.groupphase.backend.exception.UserCreateVerificationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VerificationCodeRepository;
import at.ac.tuwien.sepr.groupphase.backend.scheduler.Scheduler;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.apache.commons.text.RandomStringGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.lang.invoke.MethodHandles;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService implements IUserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;
    private final UserMapper userMapper;
    private final VerificationCodeRepository verificationCodeRepository;
    private final Scheduler scheduler;
    private final IEmailService emailService;
    private int loginAttempts = 0;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenizer jwtTokenizer, UserMapper userMapper,
                       VerificationCodeRepository verificationCodeRepository, IEmailService emailService, Scheduler scheduler) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenizer = jwtTokenizer;
        this.userMapper = userMapper;
        this.verificationCodeRepository = verificationCodeRepository;
        this.emailService = emailService;
        this.scheduler = scheduler;
    }

    @PostConstruct
    public void init() {
        LOGGER.info("Initializing Schedulers for blocked admins");
        List<User> blockedAdmins = userRepository.findUserByAdminAndBlocked(true, true);
        for (User user : blockedAdmins) {
            scheduler.scheduleAdminUnblockTask(LocalDateTime.now().plusMinutes(60), user.getId());
        }
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException, LockedException {
        LOGGER.debug("Load all user by email");
        try {
            User applicationUser = findApplicationUserByEmail(email);

            List<GrantedAuthority> grantedAuthorities;
            if (applicationUser.getAdmin()) {
                grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_ADMIN", "ROLE_USER");
            } else {
                grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_USER");
            }
            if (applicationUser.getBlocked()) {
                throw new LockedException("User account is blocked");
            }
            return new org.springframework.security.core.userdetails.User(applicationUser.getEmail(), applicationUser.getPassword(), !applicationUser.getBlocked(), true, true, true, grantedAuthorities);
        } catch (NotFoundException e) {
            throw new UsernameNotFoundException(e.getMessage(), e);
        }
    }

    @Override
    public User findApplicationUserByEmail(String email) {
        LOGGER.debug("Find application user by email");
        User applicationUser = userRepository.findUserByEmail(email);
        if (applicationUser != null) {
            return applicationUser;
        }
        throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
    }

    @Override
    public String login(UserLoginDto userLoginDto) throws LockedException, OnlyAdminException {
        LOGGER.debug("Login attempt with {}", userLoginDto.getEmail());
        UserDetails userDetails = loadUserByUsername(userLoginDto.getEmail());
        if (userDetails != null && userDetails.isAccountNonExpired() && userDetails.isCredentialsNonExpired() && passwordEncoder.matches(userLoginDto.getPassword(), userDetails.getPassword())) {
            List<String> roles = userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
            loginAttempts = 0;
            return jwtTokenizer.getAuthToken(userDetails.getUsername(), roles);
        } else {
            loginAttempts++;
            if (loginAttempts >= 5) {
                this.blockUser(this.userRepository.findUserByEmail(userLoginDto.getEmail()).getId());
            }
        }
        throw new BadCredentialsException("Username or password is incorrect");
    }

    @Override
    public void blockUser(Long id) {
        LOGGER.debug("Block user with {}", id);
        User user = userRepository.findUserById(id);
        if (user == null) {
            throw new NotFoundException("User does not exist");
        }
        if (!(user.getAdmin() && userRepository.countByAdminIsTrueAndBlockedIsFalse() <= 1)) {
            userRepository.blockUser(id);
        } else {
            throw new OnlyAdminException("Can't delete the only unblocked admin");
        }
        if (user.getAdmin()) {
            scheduler.scheduleAdminUnblockTask(LocalDateTime.now().plusMinutes(60), user.getId());
        }
    }

    @Override
    public void unblockUser(Long id) throws NotFoundException {
        LOGGER.debug("Unblock user with {}", id);
        userRepository.unblockUser(id);
    }

    @Override
    public boolean isBlocked(String email) {
        LOGGER.debug("Check if blocked user with {}", email);
        User user = userRepository.findUserByEmail(email);
        if (user == null) {
            throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
        }
        return userRepository.findByEmail(email).getBlocked();
    }

    @Override
    public UserDetailDto getByEmail(String email) throws NotFoundException {
        LOGGER.debug("Find user by email {}", email);
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
        }
        return this.userMapper.toUserDetailDto(user);
    }

    @Override
    @Transactional
    public UserDetailDto update(UserUpdateDto userDto) throws NotFoundException {
        LOGGER.debug("Update user with email {}", userDto.getEmail());
        User user = userRepository.findById(userDto.getId())
            .orElseThrow(() -> new NotFoundException("User not found"));
        user.setFirstName(userDto.getFirstName());
        user.setLastName(userDto.getLastName());
        user.setEmail(userDto.getEmail());
        if (userDto.getAdmin() != null) {
            user.setAdmin(userDto.getAdmin());
        }
        if (userDto.getBlocked() != null) {
            user.setBlocked(userDto.getBlocked());
        }
        user.setDateOfBirth(userDto.getDateOfBirth());
        if (userDto.getPassword() != null && !userDto.getPassword().isEmpty()) {
            if (!isBCryptHash(userDto.getPassword())) {
                user.setPassword(passwordEncoder.encode(userDto.getPassword()));
            } else {
                user.setPassword(userDto.getPassword());
            }
        }
        User updatedUser = userRepository.save(user);
        return userMapper.toUserDetailDto(updatedUser);
    }

    private boolean isBCryptHash(String password) {
        return password != null
            && password.length() == 60
            && password.matches("^\\$2[abxy]\\$\\d{2}\\$.{53}$");
    }

    @Override
    public UserDetailDto getById(Long id) throws NotFoundException {
        LOGGER.debug("Find user by id {}", id);
        User user = userRepository.findUserById(id);
        if (user == null) {
            throw new NotFoundException(String.format("Could not find the user with the id %s", id));
        }
        return this.userMapper.toUserDetailDto(user);
    }


    @Override
    public Page<UserListDto> getAllUsers(Pageable pageable) {
        LOGGER.debug("Get all users");
        return userRepository.findAll(pageable).map(this.userMapper::toUserListDto);
    }

    @Override
    public Page<UserListDto> search(UserSearchDto searchParams, Pageable pageable) {
        LOGGER.debug("Search for users with {}", searchParams);

        Boolean admin = searchParams.getAdmin() != null ? searchParams.getAdmin().getValue() : null;
        Boolean blocked = searchParams.getBlocked() != null ? searchParams.getBlocked().getValue() : null;

        Page<User> results = userRepository.findBySearchParams(searchParams.getFullName(), searchParams.getDateOfBirthAfter(), searchParams.getEmail(), admin, blocked, pageable);
        return results.map(this.userMapper::toUserListDto);

    }

    @Override
    @Transactional
    public UserDetailDto createUser(UserCreateDto userCreateDto) {
        LOGGER.debug("Create a new user with {}", userCreateDto.getEmail());
        userCreateDto.setPassword(passwordEncoder.encode(userCreateDto.getPassword()));
        return this.userMapper.toUserDetailDto(this.userRepository.save(this.userMapper.toUserEntity(userCreateDto)));
    }

    @Override
    public UserRegisterResponseDto createVerificationCode(UserCreateDto userCreateDto) {
        LOGGER.debug("Create a new verification code for user with {}", userCreateDto.getEmail());

        VerificationCode code = verificationCodeRepository.save(
            new VerificationCode(userCreateDto.getFirstName(), userCreateDto.getLastName(),
                userCreateDto.getEmail(), userCreateDto.getDateOfBirth(),
                false, passwordEncoder.encode(userCreateDto.getPassword()), false));
        return this.userMapper.toUserRegisterDto(userCreateDto, code.getUuid().toString());
    }

    @Override
    @Transactional
    public UserVerificationType verifyUserCode(String verificationCode) throws NotFoundException {
        LOGGER.debug("verify a verification code: {}", verificationCode);
        if (verificationCode != null) {
            UUID uuid;
            try {
                uuid = UUID.fromString(verificationCode);
            } catch (IllegalArgumentException e) {
                throw new UserCreateVerificationException("Invalid verification code format: must be a valid UUID");
            }
            Optional<VerificationCode> data = this.verificationCodeRepository.findById(uuid);
            if (data.isPresent()) {
                VerificationCode tempUserData = data.get();
                if (this.userRepository.existsByEmail(tempUserData.getEmail())) {
                    Long id = this.getByEmail(tempUserData.getEmail()).getId();
                    UserUpdateDto userDto = this.userMapper.toUserUpdateDto(tempUserData, id);
                    this.update(userDto);
                    return UserVerificationType.PASSWORD_RESET;
                }
                UserCreateDto userDto = this.userMapper.toUserCreateDto(tempUserData);
                userDto.setPassword(userDto.getPassword());
                this.userRepository.save(this.userMapper.toUserEntity(userDto));
                return UserVerificationType.REGISTER;
            } else {
                throw new NotFoundException("Verification Code not found");
            }

        } else {
            throw new UserCreateVerificationException("Verification code is null");
        }
    }

    @Override
    @Transactional
    public void deleteUser(long id) throws NotFoundException {
        LOGGER.debug("Delete user with id {}", id);
        if (!userRepository.existsById(id)) {
            throw new NotFoundException(String.format("Could not find the user with the id %s", id));
        }
        User user = userRepository.findUserById(id);
        if (!(user.getAdmin() && userRepository.countByAdminIsTrueAndBlockedIsFalse() <= 1)) {
            userRepository.deleteById(id);
        } else {
            throw new OnlyAdminException("Can't delete the only unblocked admin");
        }

    }

    @Override
    public UserRegisterResponseDto forgotPassword(UserDetailDto userDto, String frontendUrl) {
        LOGGER.debug("Forgot password for user {}", userDto.getEmail());
        String tempPassword = new RandomStringGenerator.Builder()
            .withinRange('0', 'z')
            .filteredBy(Character::isLetterOrDigit)
            .build()
            .generate(10);

        UserRegisterResponseDto userData = this.createVerificationCode(new UserCreateDto(userDto.getEmail(), tempPassword,
            userDto.isAdmin(), userDto.getFirstName(), userDto.getLastName(), userDto.getDateOfBirth(),
            userDto.isBlocked()));
        String localOrProdUri = frontendUrl.contains("localhost") ? frontendUrl : "https://25ss-se-pr-inso-19-emmxu8wosbtror3uurxnx.apps.student.inso-w.at";
        String userVerificationCode = String.format(localOrProdUri + "/api/v1/user/verificationCode?code=%s", userData.getVerificationCode());

        this.emailService.sendPasswordResetEmail(userData, userVerificationCode, tempPassword);
        return userData;
    }

}
