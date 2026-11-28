package ro.tuc.ds2026.user.dtos.builders;

import ro.tuc.ds2026.user.dtos.UserDTO;
import ro.tuc.ds2026.user.dtos.UserDetailsDTO;
import ro.tuc.ds2026.user.entities.User;

public class UserBuilder {

    private UserBuilder() {
    }

    public static UserDTO toUserDTO(User user) {
        return new UserDTO(user.getId(), user.getUsername(), user.getName(),
                user.getEmail(), user.getAddress(), user.getRole());
    }

    public static User toEntity(UserDetailsDTO dto, String encodedPassword) {
        return new User(dto.getUsername(), encodedPassword, dto.getName(),
                dto.getEmail(), dto.getAddress(), dto.getRole());
    }
}
