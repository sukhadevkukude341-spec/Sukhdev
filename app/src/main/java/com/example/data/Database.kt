package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// 1. ROOM ENTITIES (DATA MODELS)
// ==========================================

@Entity(tableName = "users")
data class User(
    @PrimaryKey val userId: String, // E.g., user phone or screen name
    val name: String,
    val phone: String,
    val email: String,
    val passwordHash: String,
    val role: String, // "ADMIN" or "CUSTOMER"
    val status: String, // "PENDING", "APPROVED", "REJECTED"
    val creationTime: Long = System.currentTimeMillis(),
    val customIdCardNumber: String? = null // Generated digital card ID
)

@Entity(tableName = "services")
data class Service(
    @PrimaryKey(autoGenerate = true) val serviceId: Int = 0,
    val title: String,
    val category: String, // "Government", "Financial", "Bill Payments", "Registration"
    val description: String,
    val basePrice: Double,
    val estimatedDays: Int = 2,
    val isAvailable: Boolean = true
)

@Entity(tableName = "service_requests")
data class ServiceRequest(
    @PrimaryKey(autoGenerate = true) val requestId: Int = 0,
    val userId: String,
    val userName: String,
    val userPhone: String,
    val serviceId: Int,
    val serviceTitle: String,
    val submissionDetails: String, // Text description / Details filled
    val status: String, // "PENDING", "IN_PROGRESS", "COMPLETED", "REJECTED"
    val adminComments: String = "",
    val priceCharged: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val completedTimestamp: Long? = null
)

@Entity(tableName = "advertisements")
data class Advertisement(
    @PrimaryKey(autoGenerate = true) val adId: Int = 0,
    val title: String,
    val content: String, // Text representation (e.g., scrolling text message)
    val adType: String, // "BANNER", "SCROLLING", "OFFER"
    val imageUrl: String? = null,
    val isActive: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true) val notificationId: Int = 0,
    val title: String,
    val message: String,
    val targetUserRole: String = "ALL", // "ALL", "CUSTOMER", "ADMIN"
    val timestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 2. DATA ACCESS OBJECT PRIVILEGES (DAOs)
// ==========================================

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY creationTime DESC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET status = :status WHERE userId = :userId")
    suspend fun updateUserStatus(userId: String, status: String)

    @Query("UPDATE users SET customIdCardNumber = :idString WHERE userId = :userId")
    suspend fun updateCustomIdCard(userId: String, idString: String)

    @Query("DELETE FROM users WHERE userId = :userId")
    suspend fun deleteUser(userId: String)
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services ORDER BY title ASC")
    fun getAllServices(): Flow<List<Service>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: Service)

    @Query("DELETE FROM services WHERE serviceId = :id")
    suspend fun deleteServiceById(id: Int)
}

@Dao
interface ServiceRequestDao {
    @Query("SELECT * FROM service_requests ORDER BY timestamp DESC")
    fun getAllRequests(): Flow<List<ServiceRequest>>

    @Query("SELECT * FROM service_requests WHERE userId = :userId ORDER BY timestamp DESC")
    fun getRequestsByUserId(userId: String): Flow<List<ServiceRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: ServiceRequest)

    @Update
    suspend fun updateRequest(request: ServiceRequest)

    @Query("UPDATE service_requests SET status = :status, adminComments = :comments, completedTimestamp = :completedTimestamp WHERE requestId = :requestId")
    suspend fun updateRequestStatus(requestId: Int, status: String, comments: String, completedTimestamp: Long?)
}

@Dao
interface AdvertisementDao {
    @Query("SELECT * FROM advertisements ORDER BY timestamp DESC")
    fun getAllAds(): Flow<List<Advertisement>>

    @Query("SELECT * FROM advertisements ORDER BY timestamp DESC")
    suspend fun getAllAdsOnce(): List<Advertisement>

    @Query("SELECT * FROM advertisements WHERE isActive = 1 ORDER BY timestamp DESC")
    fun getActiveAds(): Flow<List<Advertisement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAd(ad: Advertisement)

    @Query("UPDATE advertisements SET isActive = :isActive WHERE adId = :adId")
    suspend fun setAdActive(adId: Int, isActive: Boolean)

    @Query("DELETE FROM advertisements WHERE adId = :adId")
    suspend fun deleteAd(adId: Int)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<Notification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: Notification)

    @Query("DELETE FROM notifications WHERE notificationId = :id")
    suspend fun deleteNotificationById(id: Int)
}

// ==========================================
// 3. ROOM DATABASE PROVIDER MODULE
// ==========================================

@Database(
    entities = [
        User::class,
        Service::class,
        ServiceRequest::class,
        Advertisement::class,
        Notification::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun serviceDao(): ServiceDao
    abstract fun serviceRequestDao(): ServiceRequestDao
    abstract fun advertisementDao(): AdvertisementDao
    abstract fun notificationDao(): NotificationDao
}
