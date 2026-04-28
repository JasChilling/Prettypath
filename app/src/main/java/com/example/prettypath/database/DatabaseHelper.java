package com.example.prettypath.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.prettypath.R;
import com.example.prettypath.models.CartItem;
import com.example.prettypath.models.Product;
import com.example.prettypath.models.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * Main Database Handler for the Pretty Path application.
 * Manages tables for Users, Products, and the Shopping Cart.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "prettypath.db";
    private static final int DB_VERSION = 3;

    // Table: Users
    private static final String TABLE_USERS = "users";
    private static final String COL_ID = "_id";
    private static final String COL_EMAIL = "email";
    private static final String COL_PASSWORD = "password";
    private static final String COL_ROLE = "role"; // "admin" or "customer"

    // Table: Products
    private static final String TABLE_PRODUCTS = "products";
    private static final String COL_PRODUCT_ID = "product_id";
    private static final String COL_PRODUCT_NAME = "name";
    private static final String COL_PRODUCT_CATEGORY = "category";
    private static final String COL_PRODUCT_PRICE = "price";
    private static final String COL_PRODUCT_SALE_PRICE = "sale_price";
    private static final String COL_PRODUCT_SALE_PERCENTAGE = "sale_percentage";
    private static final String COL_PRODUCT_IMAGE = "image_res_id";
    private static final String COL_PRODUCT_IMAGE_URI = "image_uri";

    // Table: Cart
    private static final String TABLE_CART = "cart";
    private static final String COL_CART_ID = "cart_id";
    private static final String COL_CART_PRODUCT_ID = "product_id";
    private static final String COL_CART_QTY = "quantity";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_EMAIL + " TEXT UNIQUE,"
                + COL_PASSWORD + " TEXT,"
                + COL_ROLE + " TEXT)");

        // Create Products Table
        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " ("
                + COL_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_PRODUCT_NAME + " TEXT,"
                + COL_PRODUCT_CATEGORY + " TEXT,"
                + COL_PRODUCT_PRICE + " REAL,"
                + COL_PRODUCT_SALE_PRICE + " REAL,"
                + COL_PRODUCT_SALE_PERCENTAGE + " INTEGER,"
                + COL_PRODUCT_IMAGE + " INTEGER,"
                + COL_PRODUCT_IMAGE_URI + " TEXT)");

        // Create Cart Table
        db.execSQL("CREATE TABLE " + TABLE_CART + " ("
                + COL_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_CART_PRODUCT_ID + " INTEGER,"
                + COL_CART_QTY + " INTEGER DEFAULT 1,"
                + "UNIQUE(" + COL_CART_PRODUCT_ID + "))");

        // Seed initial data
        seedProducts(db);
        seedAdmin(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * Seeds a default admin account if the database is newly created.
     */
    private void seedAdmin(SQLiteDatabase db) {
        String adminEmail = "admin@prettypath.com";
        String adminPassword = hash("admin123");
        ContentValues cv = new ContentValues();
        cv.put(COL_EMAIL, adminEmail);
        cv.put(COL_PASSWORD, adminPassword);
        cv.put(COL_ROLE, "admin");
        db.insert(TABLE_USERS, null, cv);
    }

    public void ensureSeededProducts() {
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PRODUCTS, null);
        try {
            if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                seedProducts(db);
            }
        } finally {
            cursor.close();
        }
    }

    // --- USER MANAGEMENT METHODS ---

    public boolean userExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_ID}, COL_EMAIL + "=?", new String[]{email}, null, null, null);
        try { return cursor.getCount() > 0; } finally { cursor.close(); }
    }

    public boolean createUser(String email, String password, String role) {
        if (email == null || password == null) return false;
        String hashed = hash(password);
        ContentValues cv = new ContentValues();
        cv.put(COL_EMAIL, email);
        cv.put(COL_PASSWORD, hashed);
        cv.put(COL_ROLE, role);
        return getWritableDatabase().insert(TABLE_USERS, null, cv) != -1;
    }

    public boolean validateUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_PASSWORD}, COL_EMAIL + "=?", new String[]{email}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                return cursor.getString(0).equals(hash(password));
            }
        } finally { cursor.close(); }
        return false;
    }

    public String getUserRole(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_ROLE}, COL_EMAIL + "=?", new String[]{email}, null, null, null);
        try { return cursor.moveToFirst() ? cursor.getString(0) : "customer"; } finally { cursor.close(); }
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(TABLE_USERS, new String[]{COL_ID, COL_EMAIL, COL_ROLE}, null, null, null, null, null);
        try {
            while (cursor.moveToNext()) {
                users.add(new User(cursor.getLong(0), cursor.getString(1), cursor.getString(2)));
            }
        } finally { cursor.close(); }
        return users;
    }

    public void deleteUser(long userId) {
        getWritableDatabase().delete(TABLE_USERS, COL_ID + "=?", new String[]{String.valueOf(userId)});
    }

    public void updateUserRole(long userId, String newRole) {
        ContentValues cv = new ContentValues();
        cv.put(COL_ROLE, newRole);
        getWritableDatabase().update(TABLE_USERS, cv, COL_ID + "=?", new String[]{String.valueOf(userId)});
    }

    // --- PRODUCT MANAGEMENT METHODS ---

    public List<Product> getSaleProducts() {
        List<Product> products = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(TABLE_PRODUCTS, null, COL_PRODUCT_SALE_PERCENTAGE + ">0", null, null, null, COL_PRODUCT_ID + " DESC");
        try { while (cursor.moveToNext()) { products.add(mapProduct(cursor)); } } finally { cursor.close(); }
        return products;
    }

    public List<Product> getFeaturedProducts(String category) {
        List<Product> products = new ArrayList<>();
        String selection = (category != null && !"all".equalsIgnoreCase(category)) ? COL_PRODUCT_CATEGORY + "=?" : null;
        String[] selectionArgs = (selection != null) ? new String[]{category} : null;
        Cursor cursor = getReadableDatabase().query(TABLE_PRODUCTS, null, selection, selectionArgs, null, null, COL_PRODUCT_ID + " DESC");
        try { while (cursor.moveToNext()) { products.add(mapProduct(cursor)); } } finally { cursor.close(); }
        return products;
    }

    public Product getProductById(long id) {
        Cursor cursor = getReadableDatabase().query(TABLE_PRODUCTS, null, COL_PRODUCT_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        try { return cursor.moveToFirst() ? mapProduct(cursor) : null; } finally { cursor.close(); }
    }

    public long addProduct(String name, String category, double price, String imageUri) {
        ContentValues values = new ContentValues();
        values.put(COL_PRODUCT_NAME, name);
        values.put(COL_PRODUCT_CATEGORY, category);
        values.put(COL_PRODUCT_PRICE, price);
        values.put(COL_PRODUCT_IMAGE_URI, imageUri);
        return getWritableDatabase().insert(TABLE_PRODUCTS, null, values);
    }

    // --- CART MANAGEMENT METHODS ---

    public void addToCart(long productId) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.query(TABLE_CART, new String[]{COL_CART_QTY}, COL_CART_PRODUCT_ID + "=?", new String[]{String.valueOf(productId)}, null, null, null);
        try {
            if (cursor.moveToFirst()) {
                ContentValues cv = new ContentValues();
                cv.put(COL_CART_QTY, cursor.getInt(0) + 1);
                db.update(TABLE_CART, cv, COL_CART_PRODUCT_ID + "=?", new String[]{String.valueOf(productId)});
            } else {
                ContentValues cv = new ContentValues();
                cv.put(COL_CART_PRODUCT_ID, productId);
                cv.put(COL_CART_QTY, 1);
                db.insert(TABLE_CART, null, cv);
            }
        } finally { cursor.close(); }
    }

    public List<CartItem> getCartItems() {
        List<CartItem> items = new ArrayList<>();
        String query = "SELECT p.*, c." + COL_CART_QTY + " FROM " + TABLE_PRODUCTS + " p " +
                "INNER JOIN " + TABLE_CART + " c ON p." + COL_PRODUCT_ID + " = c." + COL_CART_PRODUCT_ID;
        Cursor cursor = getReadableDatabase().rawQuery(query, null);
        try {
            while (cursor.moveToNext()) {
                items.add(new CartItem(mapProduct(cursor), cursor.getInt(cursor.getColumnIndexOrThrow(COL_CART_QTY))));
            }
        } finally { cursor.close(); }
        return items;
    }

    public int getCartItemCount() {
        Cursor cursor = getReadableDatabase().rawQuery("SELECT COALESCE(SUM(" + COL_CART_QTY + "),0) FROM " + TABLE_CART, null);
        try { return cursor.moveToFirst() ? cursor.getInt(0) : 0; } finally { cursor.close(); }
    }

    public void updateCartQuantity(long productId, int newQty) {
        if (newQty <= 0) {
            removeFromCart(productId);
        } else {
            ContentValues cv = new ContentValues();
            cv.put(COL_CART_QTY, newQty);
            getWritableDatabase().update(TABLE_CART, cv, COL_CART_PRODUCT_ID + "=?", new String[]{String.valueOf(productId)});
        }
    }

    public void removeFromCart(long productId) {
        getWritableDatabase().delete(TABLE_CART, COL_CART_PRODUCT_ID + "=?", new String[]{String.valueOf(productId)});
    }

    public void clearCart() {
        getWritableDatabase().delete(TABLE_CART, null, null);
    }

    // --- UTILITY METHODS ---

    private Product mapProduct(Cursor cursor) {
        return new Product(
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_PRODUCT_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_CATEGORY)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRODUCT_PRICE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRODUCT_SALE_PRICE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_SALE_PERCENTAGE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRODUCT_IMAGE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PRODUCT_IMAGE_URI))
        );
    }

    private void seedProducts(SQLiteDatabase db) {
        insertProduct(db, "Glow Serum", "skincare", 42.00, 34.00, 19, R.drawable._451465);
        insertProduct(db, "Hydrating Mask", "skincare", 28.00, 21.00, 25, R.drawable.fa9efb0c_b311_43cb_913f_9931d27edbde);
        insertProduct(db, "Matte Lip Kit", "nails", 36.00, 0.00, 0, R.drawable.tumblr_oz1v0nkbbc1vbdodoo1_400);
        insertProduct(db, "Nail Rehab Oil", "nails", 22.00, 17.00, 22, R.drawable.wired_flat_1598_makeup);
        insertProduct(db, "Wellness Tea", "diets", 30.00, 24.00, 20, R.drawable._451465);
        insertProduct(db, "Lux Night Cream", "skincare", 50.00, 35.00, 30, R.drawable.night_cream);
        insertProduct(db, "Collagen Gummies", "diets", 48.00, 0.00, 0, R.drawable.tumblr_oz1v0nkbbc1vbdodoo1_400);
        insertProduct(db, "Soft Cleanser", "skincare", 18.00, 0.00, 0, R.drawable.fa9efb0c_b311_43cb_913f_9931d27edbde);
        insertProduct(db, "Cuticle Repair Set", "nails", 25.00, 20.00, 20, R.drawable.wired_flat_1598_makeup);
        insertProduct(db, "Complete Makeup Kit", "nails", 55.00, 45.00, 18, R.drawable.wired_flat_1598_makeup);
    }

    private void insertProduct(SQLiteDatabase db, String name, String category, double price, double salePrice, int salePercentage, int imageResId) {
        ContentValues values = new ContentValues();
        values.put(COL_PRODUCT_NAME, name);
        values.put(COL_PRODUCT_CATEGORY, category);
        values.put(COL_PRODUCT_PRICE, price);
        values.put(COL_PRODUCT_SALE_PRICE, salePrice);
        values.put(COL_PRODUCT_SALE_PERCENTAGE, salePercentage);
        values.put(COL_PRODUCT_IMAGE, imageResId);
        db.insert(TABLE_PRODUCTS, null, values);
    }

    private String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) { sb.append(String.format("%02x", b)); }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) { return input; }
    }
}
