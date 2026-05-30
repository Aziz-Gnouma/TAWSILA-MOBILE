package com.example.tawsila;

public class UserDTO {
    private String name;
    private String email;
    private String password;
    private Object profileImage;
    private String roleName;

    public UserDTO() {
        this.name = "";
        this.email = "";
        this.password = "";
        this.profileImage = null;
        this.roleName = "";
    }

    public UserDTO(String name, String email, String password, Object profileImage) {
        this.name = name != null ? name : "";
        this.email = email != null ? email : "";
        this.password = password;
        this.profileImage = profileImage;
        this.roleName = "";
    }

    public UserDTO(String name, String email, String password, Object profileImage, String roleName) {
        this.name = name != null ? name : "";
        this.email = email != null ? email : "";
        this.password = password;
        this.profileImage = profileImage;
        this.roleName = roleName != null ? roleName : "";
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Object getProfileImage() { return profileImage; }
    public String getRoleName() { return roleName; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setProfileImage(Object profileImage) { this.profileImage = profileImage; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
}
