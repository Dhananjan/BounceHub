package lk.javainstitute.bouncehub.model;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class CartManager {
    private static CartManager instance;
    private ArrayList<Product> cartProducts;

    // Private constructor to prevent direct instantiation
    private CartManager() {
        cartProducts = new ArrayList<>();
    }

    // Singleton pattern with context passed to methods
    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    // Add a product to the cart
    public void addProductToCart(Product product) {
        cartProducts.add(product);
    }

    // Retrieve the list of cart products
    public ArrayList<Product> getCartProducts() {
        return cartProducts;
    }

    // Remove a product from the cart
    public void removeProductFromCart(Product product) {
        cartProducts.remove(product);
    }

    // Save the cart to SharedPreferences
    public void saveCartToPreferences(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("cart", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Gson gson = new Gson();
        String json = gson.toJson(cartProducts);  // Serialize the cartProducts list into JSON
        editor.putString("cart_products", json);
        editor.apply();  // Save asynchronously
    }

    // Load the cart from SharedPreferences
    public void loadCartFromPreferences(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("cart", Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String json = sharedPreferences.getString("cart_products", null);
        Type type = new TypeToken<ArrayList<Product>>(){}.getType();  // Create a TypeToken for ArrayList<Product>
        cartProducts = gson.fromJson(json, type);

        if (cartProducts == null) {
            cartProducts = new ArrayList<>();  // Initialize with an empty list if no data
        }
    }

    public double getTotalPrice() {
        double total = 0.0;
        for (Product product : cartProducts) {
            total += Double.parseDouble(product.getPrice()) * product.getQuantity();
        }
        return total;
    }


}
