package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CscViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CscRepository(application)

    // Current navigation state
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Current logged in user info
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Screen State lists from database
    val users: StateFlow<List<User>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val services: StateFlow<List<Service>> = repository.allServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRequests: StateFlow<List<ServiceRequest>> = repository.allRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val advertisements: StateFlow<List<Advertisement>> = repository.allAds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<Notification>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filter requests for the logged-in customer
    val customerRequests: StateFlow<List<ServiceRequest>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                repository.getRequestsByUserId(user.userId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Feedback messages for Toast (using standard Compose channels format)
    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent = _uiEvent.asSharedFlow()

    init {
        // Enforce seeding checks during initialization to guarantee simple credential viability
        viewModelScope.launch {
            val adminUser = repository.getUserById("admin")
            if (adminUser == null) {
                repository.seedDefaultData()
            } else {
                repository.seedGovernmentUpdates()
            }
        }
    }

    // Navigation trigger
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    // Authentication procedures
    fun login(userId: String, pass: String, role: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserById(userId)
            if (user == null) {
                onResult(false, "User accounts do not exist! Register to create one.")
                _uiEvent.emit("Account not registered!")
                return@launch
            }
            if (user.passwordHash != pass) {
                onResult(false, "Invalid password combination! Please try again.")
                _uiEvent.emit("Invalid password.")
                return@launch
            }
            if (user.role != role) {
                onResult(false, "Selected role does not match account credentials.")
                _uiEvent.emit("Profile mismatch!")
                return@launch
            }
            if (user.status == "PENDING" && role == "CUSTOMER") {
                onResult(false, "Your registration is PENDING Admin approval. Please contact SK CSC Team.")
                _uiEvent.emit("Waiting for verification.")
                return@launch
            }
            if (user.status == "REJECTED" && role == "CUSTOMER") {
                onResult(false, "Your account request was REJECTED by Admin.")
                _uiEvent.emit("Account rejected.")
                return@launch
            }

            _currentUser.value = user
            _uiEvent.emit("Welcome back, ${user.name}!")
            
            if (role == "ADMIN") {
                _currentScreen.value = Screen.AdminHome
            } else {
                _currentScreen.value = Screen.CustomerHome
            }
            onResult(true, "Success")
        }
    }

    fun registerCustomer(userId: String, name: String, phone: String, email: String, pass: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            if (userId.trim().isEmpty() || pass.trim().isEmpty() || phone.trim().isEmpty() || name.trim().isEmpty()) {
                onResult(false, "Please fill in all layout text fields!")
                return@launch
            }
            val existing = repository.getUserById(userId)
            if (existing != null) {
                onResult(false, "This User ID / Phone is already registered!")
                return@launch
            }

            val newUser = User(
                userId = userId,
                name = name,
                phone = phone,
                email = email,
                passwordHash = pass,
                role = "CUSTOMER",
                status = "PENDING" // Starts pending admin approval
            )
            repository.insertUser(newUser)
            _uiEvent.emit("Registration successful! Pending Admin authorization.")
            onResult(true, "Your profile is registered successfully! Log in after Admin approves your profile.")
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentScreen.value = Screen.Splash
    }

    // Admin: Users list configuration
    fun approveUser(userId: String) {
        viewModelScope.launch {
            val user = repository.getUserById(userId)
            if (user != null) {
                val updated = user.copy(status = "APPROVED")
                repository.insertUser(updated)
                _uiEvent.emit("User Approved: ${user.name}")
                
                // Add a welcome notification
                repository.insertNotification(Notification(
                    title = "Account Verified",
                    message = "Congratulations ${user.name}! Your SK CSC access has been approved.",
                    targetUserRole = "ALL"
                ))
            }
        }
    }

    fun rejectUser(userId: String) {
        viewModelScope.launch {
            val user = repository.getUserById(userId)
            if (user != null) {
                val updated = user.copy(status = "REJECTED")
                repository.insertUser(updated)
                _uiEvent.emit("User Rejected: ${user.name}")
            }
        }
    }

    fun generateDigitalId(userId: String) {
        viewModelScope.launch {
            val serial = "SK-CSC-2026-${(100..999).random()}"
            repository.generateIdCardForUser(userId, serial)
            _uiEvent.emit("Digital ID Issued successfully: $serial")
        }
    }

    // Admin: Services CRUD actions
    fun addService(title: String, category: String, description: String, basePrice: Double, days: Int) {
        viewModelScope.launch {
            if (title.trim().isEmpty() || description.trim().isEmpty()) {
                _uiEvent.emit("Invalid service profile information!")
                return@launch
            }
            val service = Service(
                title = title,
                category = category,
                description = description,
                basePrice = basePrice,
                estimatedDays = days
            )
            repository.insertService(service)
            _uiEvent.emit("Digital Service added: $title")
        }
    }

    fun deleteService(id: Int) {
        viewModelScope.launch {
            repository.deleteService(id)
            _uiEvent.emit("Digital Service deleted!")
        }
    }

    // Customer: Submit dynamic Service Requests
    fun submitServiceRequest(service: Service, details: String) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val request = ServiceRequest(
                userId = user.userId,
                userName = user.name,
                userPhone = user.phone,
                serviceId = service.serviceId,
                serviceTitle = service.title,
                submissionDetails = details,
                status = "PENDING",
                priceCharged = service.basePrice
            )
            repository.insertRequest(request)
            _uiEvent.emit("Request submitted for: ${service.title}")

            // Put systematic notification
            repository.insertNotification(Notification(
                title = "New Service Request Raised",
                message = "${user.name} submitted a request for ${service.title}",
                targetUserRole = "ADMIN"
            ))
        }
    }

    // Admin: Update Request status, price, comment
    fun updateRequestStatus(requestId: Int, status: String, comment: String, customPrice: Double) {
        viewModelScope.launch {
            val requests = allRequests.value
            val target = requests.find { it.requestId == requestId } ?: return@launch
            
            val isCompleted = status == "COMPLETED"
            val updated = target.copy(
                status = status,
                adminComments = comment,
                priceCharged = customPrice,
                completedTimestamp = if (isCompleted) System.currentTimeMillis() else target.completedTimestamp
            )
            repository.insertRequest(updated)
            _uiEvent.emit("Request Status updated to: $status")

            // Push targeted customer update notification
            repository.insertNotification(Notification(
                title = "Service Application Update",
                message = "Your request for '${target.serviceTitle}' status changed to $status. Com: $comment",
                targetUserRole = "CUSTOMER"
            ))
        }
    }

    // Admin: Advertisements
    fun addAd(title: String, content: String, adType: String) {
        viewModelScope.launch {
            if (title.trim().isEmpty() || content.trim().isEmpty()) return@launch
            val ad = Advertisement(
                title = title,
                content = content,
                adType = adType,
                isActive = true
            )
            repository.insertAd(ad)
            _uiEvent.emit("Ad banner created: $title")
        }
    }

    fun toggleAdActive(adId: Int, current: Boolean) {
        viewModelScope.launch {
            repository.setAdActive(adId, !current)
            _uiEvent.emit("Banner state toggled!")
        }
    }

    fun deleteAd(adId: Int) {
        viewModelScope.launch {
            repository.deleteAd(adId)
            _uiEvent.emit("Ad Banner deleted!")
        }
    }

    // Admin: Customized Notifications dispatcher
    fun sendBroadcastNotification(title: String, message: String) {
        viewModelScope.launch {
            if (title.trim().isEmpty() || message.trim().isEmpty()) return@launch
            val notification = Notification(
                title = title,
                message = message,
                targetUserRole = "ALL"
            )
            repository.insertNotification(notification)
            _uiEvent.emit("Broadcast system notification released.")
        }
    }

    // Reports view calculation summary
    fun getCompletedIncomeSum(): Double {
        return allRequests.value
            .filter { it.status == "COMPLETED" }
            .sumOf { it.priceCharged }
    }

    fun getPendingRequestsCount(): Int {
        return allRequests.value.count { it.status == "PENDING" }
    }
}

// Representation routes of the main navigation application
sealed class Screen {
    object Splash : Screen()
    object Login : Screen()
    object Register : Screen()
    object AdminHome : Screen()
    object CustomerHome : Screen()
}
