package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.viewmodel.CscViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerScreen(
    viewModel: CscViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customerUser by viewModel.currentUser.collectAsState()
    
    // Core details
    val serviceList by viewModel.services.collectAsState()
    val requestList by viewModel.customerRequests.collectAsState()
    val rawBanners by viewModel.advertisements.collectAsState()
    val notificationsList by viewModel.notifications.collectAsState()
    
    var selectedTabIndex by remember { mutableStateOf(0) } // 0: Services, 1: Status, 2: ID Card, 3: Inbox
    var activeFormService by remember { mutableStateOf<Service?>(null) }
    
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("SK", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(customerUser?.name ?: "SK CSC Center", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("CSC SERVICE PORTAL", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier
                                .testTag("customer_logout_button")
                                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), CircleShape)
                                .size(40.dp)
                        ) {
                            Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Log out", tint = MaterialTheme.colorScheme.onSurface)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), thickness = 1.dp)
            }
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = selectedTabIndex == 0,
                    onClick = { selectedTabIndex = 0 },
                    icon = { Icon(Icons.Default.Widgets, contentDescription = null) },
                    label = { Text("Services", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("customer_tab_services")
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    icon = { 
                        BadgedBox(badge = {
                            val inProgressCount = requestList.count { it.status == "PENDING" || it.status == "IN_PROGRESS" }
                            if (inProgressCount > 0) {
                                Badge { Text("$inProgressCount") }
                            }
                        }) {
                            Icon(Icons.Default.Update, contentDescription = null)
                        }
                    },
                    label = { Text("Track", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("customer_tab_track")
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    icon = { Icon(Icons.Default.Badge, contentDescription = null) },
                    label = { Text("My Badge", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("customer_tab_badge")
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 3,
                    onClick = { selectedTabIndex = 3 },
                    icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null) },
                    label = { Text("Inbox", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("customer_tab_inbox")
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Ticker scroll announcements active on all tabs
            NewsMarqueeTicker(advertisements = rawBanners)
            
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTabIndex) {
                    0 -> CustomerServicesTab(
                        services = serviceList,
                        banners = rawBanners,
                        onSelectService = { activeFormService = it }
                    )
                    1 -> CustomerRequestsTab(requests = requestList)
                    2 -> CustomerIdCardTab(user = customerUser ?: User("", "", "", "", "", "", "PENDING"))
                    3 -> CustomerInboxTab(notifications = notificationsList)
                }
            }
        }
    }

    // ==========================================
    // SHEET DIALOG: SERVICE QUESTIONNAIRE FORM
    // ==========================================
    if (activeFormService != null) {
        val s = activeFormService!!
        var detailsInput by remember { mutableStateOf("") }
        var isCheckboxChecked by remember { mutableStateOf(false) }
        
        AlertDialog(
            onDismissRequest = { activeFormService = null },
            title = { Text("Submit Digital Application Form") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(s.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
                    Text(s.description, fontSize = 12.sp, color = Color.Gray)
                    
                    Badge(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), contentColor = MaterialTheme.colorScheme.secondary) {
                        Text("Base charged fee: ₹${s.basePrice} • SLA Days: ${s.estimatedDays}", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp))
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    
                    Text("Provide necessary demographic details*", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = detailsInput,
                        onValueChange = { detailsInput = it },
                        label = { Text("Enter detailed description, certificate names & registration IDs") },
                        placeholder = { Text("E.g., Pancard full correction required. Old PAN: ABCDE1234F. Date of birth needs changing from 15-08-1995 to 15-11-1995.") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("dialog_form_details"),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Terms and verification agreement Checkbox
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isCheckboxChecked,
                            onCheckedChange = { isCheckboxChecked = it },
                            modifier = Modifier.testTag("dialog_form_terms")
                        )
                        Text(
                            text = "I verify that the coordinates and e-document profiles entered above are genuine and true.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitServiceRequest(s, detailsInput)
                        activeFormService = null
                    },
                    enabled = detailsInput.trim().isNotEmpty() && isCheckboxChecked
                ) {
                    Text("Submit Application")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeFormService = null }) { Text("Cancel") }
            }
        )
    }
}

// ==========================================
// CUSTOMER TAB 0: EXPLORE SERVICE CATALOGUE
// ==========================================

@Composable
fun CustomerServicesTab(
    services: List<Service>,
    banners: List<Advertisement>,
    onSelectService: (Service) -> Unit
) {
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }
    val categories = listOf("ALL", "Government Info", "Financial", "Bill Payments", "Recharge")
    
    val filteredServices = remember(services, selectedCategoryFilter) {
        if (selectedCategoryFilter == "ALL") services else services.filter { it.category == selectedCategoryFilter }
    }
    
    val scroll = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Welcoming card banner
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(18.dp))
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Background watermarks
                Icon(
                    imageVector = Icons.Default.TravelExplore,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.05f),
                    modifier = Modifier
                        .size(140.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = 10.dp, y = 20.dp)
                )
                
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Digital Kiosk Services",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = "Submit request forms and recharges online securely. SK CSC monitors processing live.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
        
        // Horizontal advertisement slider
        ImageAdvertisementBannerList(banners = banners)
        
        Spacer(modifier = Modifier.height(2.dp))
        
        // Categories quick filtering chips row
        Text(
            text = "Browse Service Departments",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategoryFilter == cat,
                    onClick = { selectedCategoryFilter = cat },
                    label = { Text(cat, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }
        
        // Digital services lists representation
        if (filteredServices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No services configured under this catalog.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            // Display clean dynamic service layouts cards inside static layouts flow
            filteredServices.forEach { service ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectService(service) }
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.onBackground.copy(alpha = 0.04f),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val depIcon = when (service.category) {
                                "Financial" -> Icons.Default.CurrencyRupee
                                "Bill Payments" -> Icons.Default.ReceiptLong
                                "Recharge" -> Icons.Default.MobileFriendly
                                else -> Icons.Default.AccountBalance
                            }
                            Icon(imageVector = depIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = service.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = service.description,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Base Charge: ₹${service.basePrice}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = "SLA: ${service.estimatedDays} Days",
                                    fontSize = 10.sp,
                                    color = Color.LightGray
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.NavigateNext, contentDescription = "Open form", tint = Color.LightGray)
                    }
                }
            }
        }
    }
}

// ==========================================
// CUSTOMER TAB 1: SERVICE ENTTIES TRACKER
// ==========================================

@Composable
fun CustomerRequestsTab(
    requests: List<ServiceRequest>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        SectionHeader(
            title = "Digital Order Book",
            subtitle = "Monitor status checkpoints of submitted digital service applications",
            icon = Icons.Default.Update
        )
        Spacer(modifier = Modifier.height(14.dp))
        
        if (requests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.QueryStats, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(50.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No requests submitted yet.", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    Text("Select a service from the catalogue tab above to request.", fontSize = 11.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(requests) { req ->
                    val dateFormatted = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(req.timestamp))
                    
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = req.serviceTitle,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "₹${req.priceCharged}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(text = "Submitted: $dateFormatted", fontSize = 10.sp, color = Color.Gray)
                            
                            // Visual linear stepper checkpoints
                            ServiceRequestStatusProgress(currentStatus = req.status)
                            
                            if (req.adminComments.isNotEmpty()) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("ADMIN COMPILER REMARKS:", fontSize = 9.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(req.adminComments, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// CUSTOMER TAB 2: IDENTITY DIGITAL ID CARD
// ==========================================

@Composable
fun CustomerIdCardTab(
    user: User
) {
    val context = LocalContext.current
    val scroll = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = "Digital Verification Badge",
            subtitle = "Your official Common Services Center verified identity credentials",
            icon = Icons.Default.Badge
        )
        
        // Render physical horizontal card details
        DigitalIdCardView(user = user)
        
        if (user.customIdCardNumber != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.onBackground.copy(alpha = 0.04f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Identity privileges", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    IdPrivilegeItem(text = "Priority processing at local SK CSC Center.")
                    IdPrivilegeItem(text = "Consolidated online PDF updates support.")
                    IdPrivilegeItem(text = "Quick 1-click mobile DTH balance authorization.")
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            Toast.makeText(context, "Digital ID Saved locally! Reference: ${user.customIdCardNumber}", Toast.LENGTH_LONG).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("download_id_badge_button")
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Download QR Credentials Badge", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun IdPrivilegeItem(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
    }
}

// ==========================================
// CUSTOMER TAB 3: ALERTS INBOX INFO
// ==========================================

@Composable
fun CustomerInboxTab(
    notifications: List<Notification>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        SectionHeader(
            title = "Dynamic News Desk",
            subtitle = "Active broadcast updates released by administrative dispatch",
            icon = Icons.Default.NotificationsActive
        )
        
        Spacer(modifier = Modifier.height(14.dp))
        
        val regularAlerts = remember(notifications) { notifications.filter { it.targetUserRole == "ALL" || it.targetUserRole == "CUSTOMER" } }
        
        if (regularAlerts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No active announcements in your feed.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(regularAlerts) { alert ->
                    val timeString = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(alert.timestamp))
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f),
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(alert.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Text(timeString, fontSize = 9.sp, color = Color.Gray)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = alert.message,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
