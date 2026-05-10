package qa.guru.ass.model;

import java.util.List;

public class Profile {

    private String userId;
    private String username;
    private String email;
    private Preferences preferences;
    List<Notifications> notifications;

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public Preferences getPreferences() {
        return preferences;
    }

    public List<Notifications> getNotifications() {
        return notifications;
    }
}
