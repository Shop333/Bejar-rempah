package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SpiceDao {
    // Spices
    @Query("SELECT * FROM spice_products")
    fun getAllSpices(): Flow<List<SpiceProduct>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpices(spices: List<SpiceProduct>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpice(spice: SpiceProduct)

    @Update
    suspend fun updateSpice(spice: SpiceProduct)

    @Query("SELECT * FROM spice_products WHERE id = :id")
    suspend fun getSpiceById(id: String): SpiceProduct?

    @Delete
    suspend fun deleteSpice(spice: SpiceProduct)

    // Cart
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(item: CartItem)

    @Update
    suspend fun updateCartItem(item: CartItem)

    @Delete
    suspend fun deleteCartItem(item: CartItem)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Wishlist
    @Query("SELECT * FROM wishlist_items")
    fun getWishlistItems(): Flow<List<WishlistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlistItem(item: WishlistItem)

    @Delete
    suspend fun deleteWishlistItem(item: WishlistItem)

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist_items WHERE productId = :productId)")
    fun isWishlistedFlow(productId: String): Flow<Boolean>

    // Orders
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OrderItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderItem)

    @Update
    suspend fun updateOrder(order: OrderItem)

    // Recipes
    @Query("SELECT * FROM recipes")
    fun getAllRecipes(): Flow<List<SpiceRecipe>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<SpiceRecipe>)
}
