# Pretty Path - Beauty & Wellness Store

Pretty Path is a modern Android application designed for a seamless beauty and wellness shopping experience. It features a robust administrative backend for product and user management, along with a clean, responsive UI for customers.

## 🚀 Features

### For Customers
- **Product Discovery**: Browse a curated list of beauty and wellness products.
- **Categorization**: Filter products by Skin Care, Nail Care, or Diets.
- **Sale Alerts**: Clear visual indicators for discounted items with original and sale prices.
- **Detailed View**: View high-quality images and full descriptions for each item.
- **Shopping Cart**: Real-time cart management with quantity adjustments and price calculations.
- **Seamless Auth**: Secure login and registration system.

### For Admins
- **Product Management**: Add new products manually with the ability to attach images directly from the device gallery.
- **User Management Dashboard**: View all registered users, promote customers to admins, or delete accounts.
- **Exclusive Access**: Administrative tools are hidden from standard customer accounts.

## 🛠️ Technical Specifications
- **Architecture**: Organized into `activities`, `adapters`, `models`, and `database` packages for better maintainability.
- **Database**: Local persistence using **SQLite** (`DatabaseHelper`).
- **UI Components**: 
  - Multiple **RecyclerViews** (Horizontal and Grid) for efficient list rendering.
  - **NestedScrollView** for smooth scrolling of complex layouts.
  - **Custom Themes** for a consistent aesthetic.
- **Session Management**: Uses **SharedPreferences** for persistent user login and role tracking.

## 🔑 Default Admin Account
To access administrative features, use the following credentials:
- **Email**: `admin@prettypath.com`
- **Password**: `admin123`

## 📂 Project Structure
- `activities/`: Contains the controller logic for all screens.
- `adapters/`: Handles data binding for RecyclerView lists (Products, Cart, Users).
- `models/`: Plain Old Java Objects (POJOs) for data representation.
- `database/`: Centralized SQLite database management.

---
*Developed as a comprehensive Android project focusing on usability and administrative control.*
