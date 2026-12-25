package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val key: String, // "${productId}__${selectedSize}"
    val productId: String,
    val selectedSize: String,
    val quantity: Int,
    val resellerMarginPerUnit: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val placedAtMillis: Long,
    val itemsSummary: String,
    val itemCount: Int,
    val subtotal: Int,
    val couponCode: String?,
    val discountAmount: Int,
    val resellerMarginTotal: Int,
    val grandTotal: Int,
    val paymentMethod: String,
    val customerName: String,
    val customerPhone: String,
    val addressLine: String,
    val city: String,
    val state: String,
    val pincode: String,
    val statusStep: Int, // 0..4
    val isResellerOrder: Boolean,
    val heroImageRes: Int
)

@Entity(tableName = "reseller_quotes")
data class ResellerQuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val wholesalePrice: Int,
    val marginAmount: Int,
    val quantity: Int,
    val shippingFee: Int,
    val codFee: Int,
    val gstPercent: Int,
    val couponDiscount: Int,
    val customerUnitTotal: Int,
    val netProfitTotal: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "store_prefs")
data class StorePrefsEntity(
    @PrimaryKey val id: Int = 1,
    val appliedCouponCode: String? = null,
    val deliveryPincode: String = "400001"
)

@Dao
interface SabinaDao {
    // Cart
    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE `key` = :key LIMIT 1")
    suspend fun getCartItemByKey(key: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE `key` = :key")
    suspend fun deleteCartItem(key: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Wishlist
    @Query("SELECT * FROM wishlist_items ORDER BY addedAt DESC")
    fun observeWishlist(): Flow<List<WishlistItemEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist_items WHERE productId = :productId)")
    suspend fun isWishlisted(productId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addWishlist(item: WishlistItemEntity)

    @Query("DELETE FROM wishlist_items WHERE productId = :productId")
    suspend fun removeWishlist(productId: String)

    // Orders
    @Query("SELECT * FROM orders ORDER BY placedAtMillis DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE orderId = :orderId LIMIT 1")
    fun observeOrderById(orderId: String): Flow<OrderEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Query("UPDATE orders SET statusStep = :newStep WHERE orderId = :orderId")
    suspend fun updateOrderStatus(orderId: String, newStep: Int)

    // Reseller Quotes
    @Query("SELECT * FROM reseller_quotes ORDER BY createdAt DESC LIMIT 20")
    fun observeQuotes(): Flow<List<ResellerQuoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: ResellerQuoteEntity)

    @Query("DELETE FROM reseller_quotes WHERE id = :id")
    suspend fun deleteQuote(id: Long)

    // Prefs
    @Query("SELECT * FROM store_prefs WHERE id = 1 LIMIT 1")
    fun observePrefs(): Flow<StorePrefsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePrefs(prefs: StorePrefsEntity)
}

@Database(
    entities = [
        CartItemEntity::class,
        WishlistItemEntity::class,
        OrderEntity::class,
        ResellerQuoteEntity::class,
        StorePrefsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SabinaDatabase : RoomDatabase() {
    abstract fun sabinaDao(): SabinaDao

    companion object {
        @Volatile
        private var INSTANCE: SabinaDatabase? = null

        fun getInstance(context: Context): SabinaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SabinaDatabase::class.java,
                    "sabina_shop.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
