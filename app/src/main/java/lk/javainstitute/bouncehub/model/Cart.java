package lk.javainstitute.bouncehub.model;

public class Cart {



    private String name;
    private String qty;
    private String subTotal;
    private String deliveryFee;
    private String total;
    private String taxTotal;
    private String imageUrl;
    public Cart() {

    }
    public Cart(String name, String qty, String subTotal, String deliveryFee, String total, String taxTotal, String imageUrl) {
        this.name = name;
        this.qty = qty;
        this.subTotal = subTotal;
        this.deliveryFee = deliveryFee;
        this.total = total;
        this.taxTotal = taxTotal;
        this.imageUrl = imageUrl;

    }

    public String getTaxTotal() {
        return taxTotal;
    }

    public void setTaxTotal(String taxTotal) {
        this.taxTotal = taxTotal;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    public String getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(String deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public String getSubTotal() {
        return subTotal;
    }

    public void setSubTotal(String subTotal) {
        this.subTotal = subTotal;
    }

    public String getQty() {
        return qty;
    }

    public void setQty(String qty) {
        this.qty = qty;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
