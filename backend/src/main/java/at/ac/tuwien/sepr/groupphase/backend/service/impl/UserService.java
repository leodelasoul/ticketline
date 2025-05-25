package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserLoginDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.entity.User;
import at.ac.tuwien.sepr.groupphase.backend.entity.VerificationCode;
import at.ac.tuwien.sepr.groupphase.backend.enums.UserStatusSearchParameter;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.OnlyAdminException;
import at.ac.tuwien.sepr.groupphase.backend.exception.UserCreateVerificationException;
import at.ac.tuwien.sepr.groupphase.backend.mapping.UserMapper;
import at.ac.tuwien.sepr.groupphase.backend.repository.ReservationRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.SeenNewsRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.UserRepository;
import at.ac.tuwien.sepr.groupphase.backend.repository.VerificationCodeRepository;
import at.ac.tuwien.sepr.groupphase.backend.security.Cryptography;
import at.ac.tuwien.sepr.groupphase.backend.security.JwtTokenizer;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import jakarta.transaction.Transactional;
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
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService implements IUserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;
    private final SeenNewsRepository seenNewsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenizer jwtTokenizer;
    private final UserMapper userMapper;
    private final VerificationCodeRepository verificationCodeRepository;
    private int loginAttempts = 0;

    @Autowired
    public UserService(UserRepository userRepository, ReservationRepository reservationRepository, SeenNewsRepository seenNewsRepository,
                       PasswordEncoder passwordEncoder, JwtTokenizer jwtTokenizer,
                       UserMapper userMapper, VerificationCodeRepository verificationCodeRepository) {
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.seenNewsRepository = seenNewsRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenizer = jwtTokenizer;
        this.userMapper = userMapper;
        this.verificationCodeRepository = verificationCodeRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException, LockedException {
        LOGGER.debug("Load all user by email");
        try {
            User applicationUser = findApplicationUserByEmail(email);

            List<GrantedAuthority> grantedAuthorities;
            if (applicationUser.isAdmin()) {
                grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_ADMIN", "ROLE_USER");
            } else {
                grantedAuthorities = AuthorityUtils.createAuthorityList("ROLE_USER");
            }
            if (applicationUser.isBlocked()) {
                throw new LockedException("User account is blocked");
            }
            return new org.springframework.security.core.userdetails.User(applicationUser.getEmail(), applicationUser.getPassword(), !applicationUser.isBlocked(),
                true, true, true, grantedAuthorities);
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
        if (userDetails != null && userDetails.isAccountNonExpired() && userDetails.isCredentialsNonExpired()
            && passwordEncoder.matches(userLoginDto.getPassword(), userDetails.getPassword())) {
            List<String> roles = userDetails.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
            loginAttempts = 0;
            return jwtTokenizer.getAuthToken(userDetails.getUsername(), roles);
        } else {
            loginAttempts++;
            if (loginAttempts >= 5) {
                this.blockUser(userLoginDto.getEmail());
            }
        }
        throw new BadCredentialsException("Username or password is incorrect");
    }

    @Override
    public void blockUser(String email) {
        LOGGER.debug("Block user with {}", email);
        if (userRepository.countByAdminIsTrueAndBlockedIsFalse() > 1) {
            userRepository.blockUser(email);
        } else {
            if (this.findApplicationUserByEmail(email).isAdmin()) {
                throw new OnlyAdminException("Admin cannot be blocked if its the only one or no other admin is unblocked");
            }
        }
    }

    @Override
    public void unblockUser(Long id) throws NotFoundException {
        userRepository.unblockUser(id);
    }

    @Override
    public boolean isBlocked(String email) {
        User user = userRepository.findUserByEmail(email);
        if (user == null) {
            throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
        }
        return userRepository.findByEmail(email).isBlocked();
    }

    @Override
    public UserDetailDto getByEmail(String email) throws NotFoundException {
        LOGGER.debug("Find user by email");
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new NotFoundException(String.format("Could not find the user with the email address %s", email));
        }
        return this.userMapper.toUserDetailDto(user);
    }

    @Override
    public UserDetailDto getById(Long id) throws NotFoundException {
        LOGGER.debug("Find user by email");
        User user = userRepository.findUserById(id);
        if (user == null) {
            throw new NotFoundException(String.format("Could not find the user with the id %s", id));
        }
        return this.userMapper.toUserDetailDto(user);
    }


    @Override
    public Page<UserListDto> getAllUsers(Pageable pageable) {
        LOGGER.debug("Get all users");
        return userRepository.findAll(pageable)
            .map(this.userMapper::toUserListDto);
    }

    @Override
    public Page<UserListDto> search(UserSearchDto searchParams, Pageable pageable) {
        LOGGER.debug("Search for users with {}", searchParams);

        Boolean admin = searchParams.getAdmin() != null ? searchParams.getAdmin().getValue() : null;
        Boolean blocked = searchParams.getBlocked() != null ? searchParams.getBlocked().getValue() : null;

        Page<User> results = userRepository.findBySearchParams(
            searchParams.getFullName(),
            searchParams.getDateOfBirthAfter(),
            searchParams.getEmail(),
            admin,
            blocked,
            pageable
        );
        return results.map(this.userMapper::toUserListDto);

    }

    @Override
    public UserDetailDto createUser(UserCreateDto userCreateDto) {
        LOGGER.debug("Create a new user with {}", userCreateDto.getEmail());
        userCreateDto.setPassword(passwordEncoder.encode(userCreateDto.getPassword()));
        return this.userMapper.toUserDetailDto(this.userRepository.save(this.userMapper.toUserEntity(userCreateDto)));
    }

    @Override
    public UserRegisterDto createVerificationCode(UserCreateDto userCreateDto) {
        LOGGER.debug("Create a new verification code for user with {}", userCreateDto.toString());
        String encryptedUserData = "";
        try {
            encryptedUserData = Cryptography.encrypt(userCreateDto.toString());
        } catch (Exception e) {
            LOGGER.error("Could not encrypt user data", e);
        }
        VerificationCode code = verificationCodeRepository.save(new VerificationCode(encryptedUserData));
        return this.userMapper.toUserRegisterDto(userCreateDto, code.getUuid().toString());
    }

    @Override
    public UserDetailDto verify(String verificationCode) {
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
                VerificationCode encryptedUserData = data.get();
                String userDataDecrypted = "";
                try {
                    userDataDecrypted = Cryptography.decrypt(encryptedUserData.getUserData());
                } catch (Exception e) {
                    LOGGER.error("Could not decrypt user data", e);
                    return null;
                }
                UserCreateDto userDto = UserCreateDto.fromString(userDataDecrypted);
                return this.createUser(userDto);
            }

        } else {
            throw new UserCreateVerificationException("Verification code is null");
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteUser(long id) throws NotFoundException {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException(String.format("Could not find the user with the id %s", id));
        }
        User user = userRepository.findUserById(id);
        if (!(user.isAdmin() && userRepository.countByAdminIsTrueAndBlockedIsFalse() <= 1)) {
            seenNewsRepository.removeSeenNewsByUser(user);
            reservationRepository.removeReservationByUser(user);
            userRepository.deleteById(id);
        } else {
            throw new OnlyAdminException("Can't delete the only unblocked admin");
        }

    }

}
