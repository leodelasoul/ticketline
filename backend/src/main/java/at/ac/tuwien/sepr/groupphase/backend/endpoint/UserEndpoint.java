package at.ac.tuwien.sepr.groupphase.backend.endpoint;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterResponseDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserSearchDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserUpdateDto;
import at.ac.tuwien.sepr.groupphase.backend.enums.UserVerificationType;
import at.ac.tuwien.sepr.groupphase.backend.exception.NotFoundException;
import at.ac.tuwien.sepr.groupphase.backend.exception.OnlySelfUpdateException;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.lang.invoke.MethodHandles;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


@RestController
@RequestMapping(value = "/api/v1/user")
public class UserEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    private final IUserService userService;
    private final IEmailService emailService;

    public UserEndpoint(IUserService userService, IEmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }

    /**
     * REST endpoint to check whether a user is blocked.
     * http://localhost:8080/api/v1/user/blocked?email=EMAIL example
     *
     * @param email the email of the user to be checked
     * @return true if the user is blocked, false otherwise
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/blocked")
    public ResponseEntity<Boolean> isUserBlocked(@RequestParam("email") String email) {
        LOGGER.info("GET /api/v1/user/blocked");
        LOGGER.debug("request parameters: {}", email);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            boolean blocked = userService.isBlocked(email);
            return ResponseEntity.ok(blocked);
        } else {
            if (auth.getName().equals(email)) {
                boolean blocked = userService.isBlocked(email);
                return ResponseEntity.ok(blocked);
            } else {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
        }
    }

    /**
     * REST endpoint to check for a user after login their login.
     * http://localhost:8080/api/v1/user/find?email=abc@mail.com example
     *
     * @param email the email of the user to be checked
     * @return A user with detail info
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @PostAuthorize("hasRole('ADMIN') || returnObject.body.email == authentication.name")
    @GetMapping("/find")
    public ResponseEntity<UserDetailDto> getByEmail(@RequestParam("email") String email) {
        LOGGER.info("GET /api/v1/user/find");
        LOGGER.debug("request parameters: {}", email);
        return ResponseEntity.ok(userService.getByEmail(email));

    }


    /**
     * this is a multistep user create which is called from the frontend to send a 201 response but also sends an email
     * present in the usercreatedto.
     * http://localhost:8080/api/v1/user/verificationCode
     *
     * @param userDto user create data either by register or admin create functionality
     * @return user register data for a email contains the verificationcode and a few personal data
     */
    @PostMapping(value = "/verificationCode")
    public ResponseEntity<UserRegisterResponseDto> getVerificationCode(@RequestBody @Valid UserCreateDto userDto) {
        LOGGER.info("POST " + "/api/v1/user/verificationCode");

        UserRegisterResponseDto userData = userService.createVerificationCode(userDto);
        String verificationLink = ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/api/v1/user/verificationCode")
            .queryParam("code", userData.getVerificationCode())
            .toUriString();
        emailService.sendVerificationCodeEmail(userDto, verificationLink);
        return ResponseEntity.status(HttpStatus.CREATED).body(userData);
    }


    /**
     * the second step of the user create or password forget where a unique url is opened by the email and recieves the encoded url.
     * when valid a user is created
     *
     * @param code the uuid code requested by user prior
     * @return the redirected success page for either action with specific header
     */
    @PermitAll
    @GetMapping("/verificationCode")
    public ResponseEntity<Void> verifyCodeAndCreateUserOrResetPassword(
        @RequestParam("code") String code) {

        UserVerificationType verificationAction = userService.verifyUserCode(code);
        String encodedAction = URLEncoder.encode(verificationAction.name(), StandardCharsets.UTF_8);
        String frontendUrl = ServletUriComponentsBuilder.fromCurrentRequest()
            .replacePath("")
            .replaceQuery("")
            .build()
            .toUriString();

        frontendUrl = buildSecondLevelDomainname(frontendUrl);

        URI redirectUri = URI.create(frontendUrl + "/#/verification-success?action=" + encodedAction);
        return ResponseEntity.status(HttpStatus.FOUND)
            .location(redirectUri)
            .build();
    }


    /**
     * REST endpoint to check for a user after login their login.
     * http://localhost:8080/api/v1/user/find?email=abc@mail.com example
     *
     * @param id of the user to be checked
     * @return A user with detail info
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @PostAuthorize("hasRole('ADMIN') || returnObject.body.email == authentication.name")
    @GetMapping("/{id}")
    public ResponseEntity<UserDetailDto> getById(@PathVariable("id") long id) {
        LOGGER.info("GET " + "/api/v1/user/{}", id);
        return ResponseEntity.ok(userService.getById(id));
    }

    /**
     * gets all users if authorized as admin.
     *
     * @return a user list with display data
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping()
    public ResponseEntity<UserDetailDto> createUser(@Valid @RequestBody UserCreateDto userDto) {
        LOGGER.info("POST " + "/api/v1/user");
        String tempPassword = userDto.getPassword();
        UserDetailDto user = userService.createUser(userDto);
        emailService.sendUserCreateEmail(userDto, tempPassword);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    /**
     * searches for user by searchparams. main method in the frontend to load user data.
     *
     * @param searchParameters optional search params
     * @param page             send by the frontend to ask for a specfic page of all found users
     * @return the found users
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/search")
    public ResponseEntity<Page<UserListDto>> search(@Valid UserSearchDto searchParameters,
                                                    @RequestParam(value = "page", defaultValue = "0") int page) {
        LOGGER.info("GET " + "/api/v1/user");
        LOGGER.debug("request parameters: {}", searchParameters);
        Page<UserListDto> users = userService.search(searchParameters, PageRequest.of(page, 10, Sort.by(Sort.Order.asc("lastName"))));
        return ResponseEntity.ok(users);
    }

    /**
     * get all users.
     *
     * @param page send by the frontend to ask for a specfic page of all found users
     * @return all users
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping()
    public ResponseEntity<Page<UserListDto>> getUsers(@RequestParam(value = "page", defaultValue = "0") int page) {
        LOGGER.info("GET " + "/api/v1/user?page={}", page);
        Page<UserListDto> users = userService.getAllUsers(PageRequest.of(page, 10, Sort.by(Sort.Order.asc("lastName"))));
        return ResponseEntity.ok(users);
    }

    /**
     * unblocks a user by given path variable in request. in a fire and forget manner.
     *
     * @param id a user id
     * @return 204 code
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/unblock/{id}")
    public ResponseEntity<Void> unblockUser(@PathVariable("id") long id) {
        LOGGER.info("GET " + "/api/v1/user/unblock/" + "{}", id);
        userService.unblockUser(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);

    }


    /**
     * blocks a user by given path variable in request. in a fire and forget manner.
     *
     * @param id a user id
     * @return 204 code
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/block/{id}")
    public ResponseEntity<Void> blockUser(@PathVariable("id") long id) {
        LOGGER.info("GET " + "/api/v1/user/block/" + "{}", id);
        userService.blockUser(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * Removes the User with given name from System.
     *
     * @param id of a user to delete
     * @return No content response if succeeded
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") long id) {
        LOGGER.info("DELETE " + "/api/v1/user/" + "{}", id);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            userService.deleteUser(id);
        } else {
            if (userService.getByEmail(auth.getName()).getId() == id) {
                userService.deleteUser(id);
            } else {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    /**
     * updates a user or admin by id json body is validated, can only does it on themselves.
     *
     * @param id      the id that belongs to the updated user
     * @param userDto json body of updated user
     * @return a retruned dto of the updated fields
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @PostAuthorize("hasRole('ADMIN') || returnObject.body.email == authentication.name")
    @PutMapping({"{id}"})
    public ResponseEntity<UserDetailDto> update(@PathVariable("id") long id, @RequestBody @Valid UserUpdateDto userDto) {
        LOGGER.info("POST " + "/api/v1/user/" + "{}", id);
        if (userDto.getId() == id) {
            UserDetailDto user = userService.update(userDto);
            return ResponseEntity.ok(user);
        } else {
            throw new OnlySelfUpdateException("You can only update your own account");
        }
    }

    /**
     * forgot password endpoint that takes a valid email, does not leak email existence to the user.
     *
     * @param email the requested
     * @return 200 http status
     */
    @PermitAll
    @PostMapping("/passwordReset")
    public ResponseEntity<Void> forgotPassword(@RequestParam(name = "email")
                                               @NotBlank(message = "Cannot be blank")
                                               @Email(message = "Invalid email format given") String email) {
        LOGGER.info("POST " + "/api/v1/user/passwordReset");
        LOGGER.debug("request parameters: {}", email);
        String frontendUrl = ServletUriComponentsBuilder.fromCurrentRequest()
            .replacePath("")
            .replaceQuery("")
            .build()
            .toUriString();
        try {
            UserDetailDto user = userService.getByEmail(email);
            if (user != null) {
                this.userService.forgotPassword(user, frontendUrl);
                return new ResponseEntity<>(HttpStatus.OK);
            }
        } catch (NotFoundException e) {
            LOGGER.warn("User email does not exist {}", email);
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }


    private String buildSecondLevelDomainname(String backendUrl) {
        if (backendUrl.contains("localhost")) { //development
            return backendUrl.replace(":8080", ":4200");
        } else { //prod
            return "https://25ss-se-pr-inso-19-emmxu8wosbtror3uurxnx.apps.student.inso-w.at";
        }
    }

}
