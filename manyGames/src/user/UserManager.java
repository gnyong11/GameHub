package user;

import util.FileUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UserManager {
    private static final String MEMBER_FILE = "members.txt";

    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        for (String line : FileUtil.readLines(MEMBER_FILE)) {
            User user = User.fromFileLine(line);
            if (user != null) {
                users.add(user);
            }
        }
        return users;
    }

    public User findByLogin(String id, String password) {
        for (User user : findAll()) {
            if (user.getId().equals(id) && user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    public boolean existsById(String id) {
        for (User user : findAll()) {
            if (user.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    public boolean existsByNickname(String nickname) {
        for (User user : findAll()) {
            if (user.getNickname().equals(nickname)) {
                return true;
            }
        }
        return false;
    }

    public void addUser(User user) throws IOException {
        FileUtil.appendLine(MEMBER_FILE, user.toFileLine());
    }
}
