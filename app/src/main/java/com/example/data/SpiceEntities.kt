package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "spice_products")
data class SpiceProduct(
    @PrimaryKey val id: String,
    val name: String,
    val latinName: String,
    val category: String, // Rempah Basah, Rempah Kering, Bumbu Racikan, Rempah Herbal & Jamu, Produk Organik
    val origin: String,
    val benefits: String,
    val pricePer100g: Double,
    val pricePerKg: Double,
    val stockGrams: Double,
    val rating: Float,
    val isOrganic: Boolean,
    val description: String,
    val localImageName: String // string descriptor for icons/colors
)

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productId: String,
    val weightOptionGrams: Int, // 50, 100, 250, 500, 1000
    val quantity: Int
)

@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey val productId: String
)

@Entity(tableName = "orders")
data class OrderItem(
    @PrimaryKey val orderId: String,
    val timestamp: Long,
    val status: String, // Diproses, Dikemas, Dikirim, Tiba
    val totalPrice: Double,
    val itemsSummary: String, // format: "Cengkeh Premium (100g) x2 || Pala Banda (50g) x1"
    val courier: String,
    val trackingNo: String,
    val discountName: String? = null,
    val discountValue: Double = 0.0
)

@Entity(tableName = "recipes")
data class SpiceRecipe(
    @PrimaryKey val id: String,
    val title: String,
    val origin: String,
    val difficulty: String, // Mudah, Sedang, Sulit
    val cookingTime: String,
    val tutorialText: String,
    val instructions: String, // Dot split lines
    val ingredientsSummary: String, // format: "Cengkeh:100||Pala:50||Jahe:250" mapped to ID and weight required
    val rawIngredientsList: String // display text list
)
