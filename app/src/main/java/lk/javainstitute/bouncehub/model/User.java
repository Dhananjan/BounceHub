package lk.javainstitute.bouncehub.model;

public class User {

    private String name;
    private String mobile;

    private String email;
    private String city;
    private  String  username;
    private String password;

    public User(){

    }
    public User(String name, String mobile, String email, String city, String username, String password) {
        this.name = name;
        this.mobile = mobile;
        this.email = email;
        this.city = city;
        this.username = username;
        this.password = password;
    }
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


}
