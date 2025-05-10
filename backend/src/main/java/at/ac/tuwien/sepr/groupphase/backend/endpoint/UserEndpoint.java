package at.ac.tuwien.sepr.groupphase.backend.endpoint;


import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserDetailDto;
import at.ac.tuwien.sepr.groupphase.backend.endpoint.dto.UserListDto;
import at.ac.tuwien.sepr.groupphase.backend.service.IUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.invoke.MethodHandles;
import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/user")
public class UserEndpoint {

    private static final Logger LOGGER = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


    private final IUserService userService;

    public UserEndpoint(IUserService userService) {
        this.userService = userService;
    }

    /**
     * REST endpoint to check whether a user is blocked.
     * http://localhost:8080/api/v1/user/blocked?userId=1 example
     *
     * @param email the email of the user to be checked
     * @return true if the user is blocked, false otherwise
     */
    @GetMapping("/blocked")
    public ResponseEntity<Boolean> isUserBlocked(@RequestParam("email") String email) {
        boolean blocked = userService.isBlocked(email);
        return ResponseEntity.ok(blocked);
    }

    /**
     * REST endpoint to check whether a user is blocked.
     * http://localhost:8080/api/v1/user?=abc@mail.com example
     *
     * @param email the email of the user to be checked
     * @return A user with detail info
     */
    @GetMapping("/")
    public ResponseEntity<UserDetailDto> getByEmail(@RequestParam("email") String email) {
        UserDetailDto user = userService.getByEmail(email);
        return ResponseEntity.ok(user);
    }


    /**
     * gets all users if authorized as admin.
     *
     * @return a user list with display data
     */
    @GetMapping()
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserListDto>> getUsers() {
        LOGGER.info("GET " + "/api/v1/user");
        List<UserListDto> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}
