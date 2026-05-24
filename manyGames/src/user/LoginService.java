package user;

import java.io.IOException;

public class LoginService {
    private final UserManager userManager = new UserManager();

    public User login(String id, String password) {
        return userManager.findByLogin(id, password);
    }

    public SignUpResult signUp(String id, String password, String nickname) {
        if (id.isBlank() || password.isBlank() || nickname.isBlank()) {
            return SignUpResult.EMPTY_FIELD;
        }
        if (userManager.existsById(id)) {
            return SignUpResult.DUPLICATE_ID;
        }
        if (userManager.existsByNickname(nickname)) {
            return SignUpResult.DUPLICATE_NICKNAME;
        }

        try {
            userManager.addUser(new User(id, password, nickname));
            return SignUpResult.SUCCESS;
        } catch (IOException e) {
            return SignUpResult.FILE_ERROR;
        }
    }

    public enum SignUpResult {
        SUCCESS,
        EMPTY_FIELD,
        DUPLICATE_ID,
        DUPLICATE_NICKNAME,
        FILE_ERROR
    }
}
