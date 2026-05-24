package user;

public class User {
    private final String id;
    private final String password;
    private final String nickname;

    public User(String id, String password, String nickname) {
        this.id = id;
        this.password = password;
        this.nickname = nickname;
    }

    public String getId() {
        return id;
    }

    public String getPassword() {
        return password;
    }

    public String getNickname() {
        return nickname;
    }

    public String toFileLine() {
        return id + "," + password + "," + nickname;
    }

    public static User fromFileLine(String line) {
        String[] info = line.split(",");
        if (info.length != 3) {
            return null;
        }
        return new User(info[0], info[1], info[2]);
    }
}
