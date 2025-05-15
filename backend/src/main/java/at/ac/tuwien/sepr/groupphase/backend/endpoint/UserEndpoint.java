package at.ac.tuwien.sepr.groupphase.backend.endpoint;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserCreateDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserListDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserRegisterDto;
import at.ac.tuwien.sepr.groupphase.backend.service.IEmailService;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.net.URI;
import java.util.List;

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
     * http://localhost:8080/api/v1/user/blocked?userId=1 example
     *
     * @param email the email of the user to be checked
     * @return true if the user is blocked, false otherwise
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("/blocked")
    public ResponseEntity<Boolean> isUserBlocked(@RequestParam("email") String email) {
        boolean blocked = userService.isBlocked(email);
        return ResponseEntity.ok(blocked);
    }

    /**
     * REST endpoint to check for a user after login their login.
     * http://localhost:8080/api/v1/user/find?email=abc@mail.com example
     *
     * @param email the email of the user to be checked
     * @return A user with detail info
     */
    @PreAuthorize("hasRole('ADMIN') || hasRole('USER')")
    @GetMapping("find")
    public ResponseEntity<UserDetailDto> getByEmail(@RequestParam("email") String email) {
        UserDetailDto user = userService.getByEmail(email);
        return ResponseEntity.ok(user);
    }


    /**
     * this is a mutlistep user create which is called from the frontend to send a 201 response but also sends an email
     * present in the usercreatedto.
     * http://localhost:8080/api/v1/user/verificationCode
     *
     * @param userDto user create data either by register or admin create functionality
     * @return user register data for a email contains the verificationcode and a few personal data
     */
    @PostMapping(value = "/verificationCode")
    public ResponseEntity<UserRegisterDto> getVerificationCode(@RequestBody @Valid UserCreateDto userDto) {
        UserRegisterDto userData = userService.createVerificationCode(userDto);
        String verificationLink = String.format("http://localhost:8080/api/v1/user/verificationCode?code=%s", userData.getVerificationCode());
        emailService.sendVerificationCodeEmail(userDto, verificationLink);
        return ResponseEntity.status(HttpStatus.CREATED).body(userData);
    }


    /**
     * the second step of the user create where a unique url is opened by the email and recieves the encoded url.
     * when valid a user is created
     *
     * @param code the uuid code to be associsated with the
     * @return full data for created user
     */
    @PermitAll
    @GetMapping("/verificationCode")
    public ResponseEntity<UserDetailDto> verifyCodeAndCreateUser(@RequestParam("code") String code) {
        LOGGER.info("GET " + "/api/v1/user/verificationCode");
        UserDetailDto user = userService.verify(code);
        URI redirectUri = URI.create("http://localhost:4200/#/verification-success");
        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(redirectUri);
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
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
     * gets all users if authorized as admin.
     *
     * @return a user list with display data
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping()
    public ResponseEntity<List<UserListDto>> getUsers() {
        LOGGER.info("GET " + "/api/v1/user");
        List<UserListDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}
