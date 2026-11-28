package ro.tuc.ds2026.user.dtos;

import ro.tuc.ds2026.user.entities.UserRole;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Request body for creating / updating a user.
 * The password is mandatory on create and optional on update (kept unchanged when missing).
 */
public class UserDetailsDTO {

    @NotBlank
    @Size(min = 3, max = 50)
    private String username;

    @Size(min = 4, max = 100)
    private String password;

    @NotBlank
    private String name;

    @Email
    private String email;

    private String address;

    @NotNull
    private UserRole role;

    public UserDetailsDTO() {
    }

    public UserDetailsDTO(String username, String password, String name, String email, String address, UserRole role) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.address = address;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}
