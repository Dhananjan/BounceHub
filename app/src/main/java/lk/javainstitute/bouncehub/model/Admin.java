package lk.javainstitute.bouncehub.model;

public class Admin {

    private String email;
    private String nic;
    private String mobile;
    private String address;
    private String password;

    public Admin(){

    }

    public Admin(String email, String nic, String address, String mobile, String password) {
        this.email = email;
        this.nic = nic;
        this.mobile = mobile;
        this.address = address;
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getNic() {
        return nic;
    }

    public void setNic(String nic) {
        this.nic = nic;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
