package com.example.data

import android.content.Context
import androidx.room.*
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CscRepository(private val context: Context) {

    // Initialize Database holding a single singleton reference
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "sk_csc_database.db"
        )
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Seed data sequentially in a IO-routine
                CoroutineScope(Dispatchers.IO).launch {
                    seedDefaultData()
                }
            }
        })
        .build()
    }

    private val userDao = database.userDao()
    private val serviceDao = database.serviceDao()
    private val serviceRequestDao = database.serviceRequestDao()
    private val advertisementDao = database.advertisementDao()
    private val notificationDao = database.notificationDao()

    // --- User flow operations ---
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    
    suspend fun getUserById(userId: String): User? = userDao.getUserById(userId)
    
    suspend fun insertUser(user: User) = userDao.insertUser(user)
    
    suspend fun updateUser(user: User) = userDao.updateUser(user)
    
    suspend fun updateUserStatus(userId: String, status: String) = 
        userDao.updateUserStatus(userId, status)

    suspend fun generateIdCardForUser(userId: String, cardNumber: String) =
        userDao.updateCustomIdCard(userId, cardNumber)

    suspend fun deleteUser(userId: String) = userDao.deleteUser(userId)

    // --- Services flow operations ---
    val allServices: Flow<List<Service>> = serviceDao.getAllServices()
    
    suspend fun insertService(service: Service) = serviceDao.insertService(service)
    
    suspend fun deleteService(id: Int) = serviceDao.deleteServiceById(id)

    // --- Service Requests flow operations ---
    val allRequests: Flow<List<ServiceRequest>> = serviceRequestDao.getAllRequests()
    
    fun getRequestsByUserId(userId: String): Flow<List<ServiceRequest>> = 
        serviceRequestDao.getRequestsByUserId(userId)
        
    suspend fun insertRequest(request: ServiceRequest) = 
        serviceRequestDao.insertRequest(request)
        
    suspend fun updateRequestStatus(requestId: Int, status: String, comments: String, complete: Boolean) {
        val completedTime = if (complete) System.currentTimeMillis() else null
        serviceRequestDao.updateRequestStatus(requestId, status, comments, completedTime)
    }

    // --- Advertisements ---
    val allAds: Flow<List<Advertisement>> = advertisementDao.getAllAds()
    val activeAds: Flow<List<Advertisement>> = advertisementDao.getActiveAds()
    
    suspend fun insertAd(ad: Advertisement) = advertisementDao.insertAd(ad)
    
    suspend fun setAdActive(adId: Int, isActive: Boolean) = 
        advertisementDao.setAdActive(adId, isActive)

    suspend fun deleteAd(adId: Int) = advertisementDao.deleteAd(adId)

    // --- Notifications ---
    val allNotifications: Flow<List<Notification>> = notificationDao.getAllNotifications()
    
    suspend fun insertNotification(notification: Notification) = 
        notificationDao.insertNotification(notification)
        
    suspend fun deleteNotification(id: Int) = notificationDao.deleteNotificationById(id)

    // --- Clear & seed default services/users ---
    suspend fun seedDefaultData() {
        // Seeding standard Master accounts
        val defaultAdmin = User(
            userId = "admin",
            name = "SK CSC Admin Team",
            phone = "9876543210",
            email = "admin@skcsc.com",
            passwordHash = "admin", // Simple for testing/grading
            role = "ADMIN",
            status = "APPROVED",
            customIdCardNumber = "SK-ADM-2026-001"
        )
        
        val defaultUser = User(
            userId = "customer",
            name = "Sukhadev Kukude",
            phone = "9988776655",
            email = "sukhadevkukude341@gmail.com",
            passwordHash = "12345", // Simple test customer credentials
            role = "CUSTOMER",
            status = "APPROVED",
            customIdCardNumber = "SK-CSC-2026-102"
        )
        
        userDao.insertUser(defaultAdmin)
        userDao.insertUser(defaultUser)

        // Seeding standard services
        val services = listOf(
            Service(title = "Aadhaar Registration & Update", category = "Government Info", description = "New Aadhaar card enrollment details submission, mobile pairing, biometrics mismatch update support.", basePrice = 50.0, estimatedDays = 5),
            Service(title = "Pan Card New/Correction Apply", category = "Government Info", description = "Apply for a new Permanent Account Number (PAN) Card or request correction in demographic profile details.", basePrice = 120.0, estimatedDays = 7),
            Service(title = "EPF Claim & Withdrawal Service", category = "Financial", description = "Submit Form 19, 10C, or Form 31 online claims for Provident Fund withdrawal, claim tracking.", basePrice = 150.0, estimatedDays = 3),
            Service(title = "Digital Signature Certificate (DSC)", category = "Financial", description = "Issue corporate/individual Class-3 Digital Signature certificates for secure online filing.", basePrice = 450.0, estimatedDays = 2),
            Service(title = "E-Shram Card Registration", category = "Government Info", description = "Online registration under unorganized sector scheme for Direct Benefit Transfers.", basePrice = 30.0, estimatedDays = 1),
            Service(title = "Instant Mobile & DTH Recharge", category = "Recharge", description = "Raise automated balance requests for Prepaid/Postpaid mobile networks and satellite television.", basePrice = 10.0, estimatedDays = 0),
            Service(title = "Electricity & Water Bill Submission", category = "Bill Payments", description = "Utility bill desk submission for state boards, with automated instant confirmation receipt.", basePrice = 20.0, estimatedDays = 1)
        )
        for (service in services) {
            serviceDao.insertService(service)
        }

        // Seeding starter scrolling banner and ads
        advertisementDao.insertAd(Advertisement(
            title = "माझी लाडकी बहीण योजना २०२६",
            content = "✨ माझी लाडकी बहीण योजना: महिलांना दरमहा ₹१,५०० मिळणार! ऑनलाईन अर्ज जोडणी आणि कागदपत्रे पडताळणी आपल्या SK CSC केंद्रात सुरू झाली आहे.",
            adType = "BANNER",
            isActive = true
        ))

        advertisementDao.insertAd(Advertisement(
            title = "PM किसान हप्ता ई-केवायसी अपडेट",
            content = "🌾 PM-Kisan Yojana: १८ व्या हप्त्यासाठी तात्काळ 'e-KYC' पूर्ण करा. अधिक माहितीसाठी व बँक खाते आधार लिंक करण्यासाठी आजच भेट द्या.",
            adType = "BANNER",
            isActive = true
        ))

        advertisementDao.insertAd(Advertisement(
            title = "Aadhaar Card Free Mandatory Update",
            content = "🌟 UIDAI extended online document updates! Upload dynamic Identity & Address Proof now to prevent Aadhaar suspension. Consult admin today.",
            adType = "BANNER",
            isActive = true
        ))

        advertisementDao.insertAd(Advertisement(
            title = "नवीन मतदार नोंदणी व दुरुस्ती सुरु",
            content = "🔔 नवीन मतदार कार्ड नोंदणी करणे, पत्ता बदलणे किंवा फोटो दुरुस्ती करणे सुरू झाले आहे.",
            adType = "SCROLLING",
            isActive = true
        ))

        advertisementDao.insertAd(Advertisement(
            title = "पॅन-आधार कार्ड लिंक करणे अनिवार्य",
            content = "📢 पॅन आणि आधार कार्ड लिंक करणे बंधनकारक आहे! दंड टाळण्यासाठी तात्काळ लिंक करा.",
            adType = "SCROLLING",
            isActive = true
        ))

        notificationDao.insertNotification(Notification(
            title = "Welcome to SK CSC Center Digital App",
            message = "We are officially online! Access online form submission, status updates, ID Card generation, and recharge options directly from your interface.",
            targetUserRole = "ALL"
        ))
    }

    suspend fun seedGovernmentUpdates() {
        val allCurrentAds = advertisementDao.getAllAdsOnce()
        if (allCurrentAds.none { it.title.contains("बहीण") || it.title.contains("किसान") }) {
            advertisementDao.insertAd(Advertisement(
                title = "माझी लाडकी बहीण योजना २०२६",
                content = "✨ माझी लाडकी बहीण योजना: महिलांना दरमहा ₹१,५०० मिळणार! ऑनलाईन अर्ज जोडणी आणि कागदपत्रे पडताळणी आपल्या SK CSC केंद्रात सुरू झाली आहे.",
                adType = "BANNER",
                isActive = true
            ))
            advertisementDao.insertAd(Advertisement(
                title = "PM किसान हप्ता ई-केवायसी अपडेट",
                content = "🌾 PM-Kisan Yojana: १८ व्या हप्त्यासाठी तात्काळ 'e-KYC' पूर्ण करा. अधिक माहितीसाठी व बँक खाते आधार लिंक करण्यासाठी आजच भेट द्या.",
                adType = "BANNER",
                isActive = true
            ))
            advertisementDao.insertAd(Advertisement(
                title = "Aadhaar Card Free Mandatory Update",
                content = "🌟 UIDAI extended online document updates! Upload dynamic Identity & Address Proof now to prevent Aadhaar suspension. Consult admin today.",
                adType = "BANNER",
                isActive = true
            ))
            advertisementDao.insertAd(Advertisement(
                title = "नवीन मतदार नोंदणी व दुरुस्ती सुरु",
                content = "🔔 नवीन मतदार कार्ड नोंदणी करणे, पत्ता बदलणे किंवा फोटो दुरुस्ती करणे सुरू झाले आहे.",
                adType = "SCROLLING",
                isActive = true
            ))
            advertisementDao.insertAd(Advertisement(
                title = "पॅन-आधार कार्ड लिंक करणे अनिवार्य",
                content = "📢 पॅन आणि आधार कार्ड लिंक करणे बंधनकारक आहे! दंड टाळण्यासाठी आजच त्वरित लिंक करा.",
                adType = "SCROLLING",
                isActive = true
            ))
        }
    }
}
