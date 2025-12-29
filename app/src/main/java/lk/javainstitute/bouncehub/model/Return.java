package lk.javainstitute.bouncehub.model;

public class Return {
    private String imageUrl;
    private String name;
    private int qty; // Changed from String to int

    public Return() {
    }

    public Return(String name, int qty, String imageUrl) {
        this.name = name;
        this.qty = qty;
        this.imageUrl = imageUrl;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
