package ro.tuc.ds2026.user.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2026.user.dtos.LoginDTO;
import ro.tuc.ds2026.user.dtos.UserDTO;
import ro.tuc.ds2026.user.dtos.UserDetailsDTO;
import ro.tuc.ds2026.user.services.UserService;

import javax.validation.Valid;
import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping(value = "/users")
@Tag(name = "Users", description = "CRUD operations on user accounts")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping()
    @Operation(summary = "Get all users")
    @ApiResponse(responseCode = "200", description = "List of users (without passwords)")
    public ResponseEntity<List<UserDTO>> getUsers() {
        return new ResponseEntity<>(userService.findUsers(), HttpStatus.OK);
    }

    @GetMapping(value = "/{id}")
    @Operation(summary = "Get a user by id")
    @ApiResponse(responseCode = "200", description = "The user")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<UserDTO> getUser(@Parameter(description = "User id") @PathVariable("id") UUID userId) {
        return new ResponseEntity<>(userService.findUserById(userId), HttpStatus.OK);
    }

    @PostMapping()
    @Operation(summary = "Create a user", description = "Also registers the user id in the device service")
    @ApiResponse(responseCode = "201", description = "Id of the created user")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "409", description = "Username already exists")
    public ResponseEntity<UUID> insertUser(@Valid @RequestBody UserDetailsDTO userDTO) {
        return new ResponseEntity<>(userService.insert(userDTO), HttpStatus.CREATED);
    }

    @PostMapping(value = "/login")
    @Operation(summary = "Login", description = "Checks the credentials and returns the user (with its role)")
    @ApiResponse(responseCode = "200", description = "The logged in user")
    @ApiResponse(responseCode = "401", description = "Invalid username or password")
    public ResponseEntity<UserDTO> login(@Valid @RequestBody LoginDTO loginDTO) {
        return new ResponseEntity<>(userService.login(loginDTO), HttpStatus.OK);
    }

    @PutMapping(value = "/{id}")
    @Operation(summary = "Update a user", description = "Password is changed only if a non-empty one is sent")
    @ApiResponse(responseCode = "200", description = "The updated user")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<UserDTO> updateUser(@Parameter(description = "User id") @PathVariable("id") UUID userId,
                                              @Valid @RequestBody UserDetailsDTO userDTO) {
        return new ResponseEntity<>(userService.update(userId, userDTO), HttpStatus.OK);
    }

    @DeleteMapping(value = "/{id}")
    @Operation(summary = "Delete a user", description = "Also removes the user's device associations")
    @ApiResponse(responseCode = "204", description = "User deleted")
    @ApiResponse(responseCode = "404", description = "User not found")
    public ResponseEntity<Void> deleteUser(@Parameter(description = "User id") @PathVariable("id") UUID userId) {
        userService.delete(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
