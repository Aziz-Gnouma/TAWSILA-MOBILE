package com.example.tawsila;

public class ClientDTO {
    private long id;
    private String name;
    private String email;
    private String password;
    private Object profileImage;
    private String roleName;
    private boolean active = true;

    public ClientDTO() {
        this.name = "";
        this.email = "";
        this.password = "";
        this.profileImage = null;
        this.roleName = "";
        this.active = true;
    }

    public ClientDTO(long id, String name, String email, String password, Object profileImage, String roleName) {
        this.id = id;
        this.name = name != null ? name : "";
        this.email = email != null ? email : "";
        this.password = password;
        this.profileImage = profileImage;
        this.roleName = roleName != null ? roleName : "";
        this.active = true;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Object getProfileImage() { return profileImage; }
    public String getRoleName() { return roleName; }
    public boolean isActive() { return active; }

    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setProfileImage(Object profileImage) { this.profileImage = profileImage; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public void setActive(boolean active) { this.active = active; }
}
