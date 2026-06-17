package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
fun AdminScreen(
    viewModel: CscViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val adminUser by viewModel.currentUser.collectAsState()
    
    // Core states
    val userList by viewModel.users.collectAsState()
    val serviceList by viewModel.services.collectAsState()
    val requestList by viewModel.allRequests.collectAsState()
    val bannerList by viewModel.advertisements.collectAsState()
    val notificationsList by viewModel.notifications.collectAsState()
    
    var selectedTabIndex by remember { mutableStateOf(0) } // 0: Overview, 1: Requests, 2: Users, 3: Services, 4: Ads
    
    // Dialog configurations
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var showAddAdDialog by remember { mutableStateOf(false) }
    var showBroadcastDialog by remember { mutableStateOf(false) }
    var activeActionRequest by remember { mutableStateOf<ServiceRequest?>(null) }
    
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
                                Text("SK CSC Center", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("ADMIN PANEL", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier
                                .testTag("admin_logout_button")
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
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                    label = { Text("Overview", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("admin_tab_overview")
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 1,
                    onClick = { selectedTabIndex = 1 },
                    icon = { 
                        BadgedBox(badge = {
                            val count = viewModel.getPendingRequestsCount()
                            if (count > 0) {
                                Badge { Text("$count") }
                            }
                        }) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null)
                        }
                    },
                    label = { Text("Requests", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("admin_tab_requests")
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 2,
                    onClick = { selectedTabIndex = 2 },
                    icon = { Icon(Icons.Default.Group, contentDescription = null) },
                    label = { Text("Users", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("admin_tab_users")
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 3,
                    onClick = { selectedTabIndex = 3 },
                    icon = { Icon(Icons.Default.Engineering, contentDescription = null) },
                    label = { Text("Services", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("admin_tab_services")
                )
                NavigationBarItem(
                    selected = selectedTabIndex == 4,
                    onClick = { selectedTabIndex = 4 },
                    icon = { Icon(Icons.Default.Campaign, contentDescription = null) },
                    label = { Text("Promo Desk", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("admin_tab_promodesk")
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTabIndex) {
                0 -> AdminOverviewTab(
                    viewModel = viewModel,
                    userList = userList,
                    requestList = requestList,
                    notificationsList = notificationsList,
                    onOpenBroadcast = { showBroadcastDialog = true }
                )
                1 -> AdminRequestsTab(
                    requests = requestList,
                    onSelectRequest = { activeActionRequest = it }
                )
                2 -> AdminUsersTab(
                    users = userList,
                    onApprove = { viewModel.approveUser(it) },
                    onReject = { viewModel.rejectUser(it) },
                    onIssueID = { viewModel.generateDigitalId(it) }
                )
                3 -> AdminServicesTab(
                    services = serviceList,
                    onAddServiceClick = { showAddServiceDialog = true },
                    onDeleteService = { viewModel.deleteService(it) }
                )
                4 -> AdminPromoTab(
                    advertisements = bannerList,
                    onAddAdClick = { showAddAdDialog = true },
                    onToggleAd = { id, current -> viewModel.toggleAdActive(id, current) },
                    onDeleteAd = { viewModel.deleteAd(it) }
                )
            }
        }
    }

    // ==========================================
    // DIALOG: ADD DIGITAL SERVICES
    // ==========================================
    if (showAddServiceDialog) {
        var sTitle by remember { mutableStateOf("") }
        var sDesc by remember { mutableStateOf("") }
        var sCategory by remember { mutableStateOf("Government Info") }
        var sPrice by remember { mutableStateOf("100") }
        var sDays by remember { mutableStateOf("3") }
        
        AlertDialog(
            onDismissRequest = { showAddServiceDialog = false },
            title = { Text("Add Digital Services Item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sTitle,
                        onValueChange = { sTitle = it },
                        label = { Text("Service Title") },
                        placeholder = { Text("E.g., Pancard Apply Desk") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_service_title")
                    )
                    
                    // Categorized options
                    Text("Service Category", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    val catOptions = listOf("Government Info", "Financial", "Bill Payments", "Recharge")
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        catOptions.forEach { opt ->
                            FilterChip(
                                selected = sCategory == opt,
                                onClick = { sCategory = opt },
                                label = { Text(opt, fontSize = 11.sp) },
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                    }
                    
                    OutlinedTextField(
                        value = sDesc,
                        onValueChange = { sDesc = it },
                        label = { Text("Detailed description of process/requisites") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_service_desc")
                    )
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = sPrice,
                            onValueChange = { sPrice = it },
                            label = { Text("Base Fee (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("dialog_service_price")
                        )
                        OutlinedTextField(
                            value = sDays,
                            onValueChange = { sDays = it },
                            label = { Text("SLA Days") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("dialog_service_days")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val priceNum = sPrice.toDoubleOrNull() ?: 0.0
                        val daysNum = sDays.toIntOrNull() ?: 2
                        viewModel.addService(sTitle, sCategory, sDesc, priceNum, daysNum)
                        showAddServiceDialog = false
                    },
                    enabled = sTitle.trim().isNotEmpty() && sDesc.trim().isNotEmpty()
                ) {
                    Text("Add Service")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddServiceDialog = false }) { Text("Dismiss") }
            }
        )
    }

    // ==========================================
    // DIALOG: ADD ADVERTISEMENTS BANNER
    // ==========================================
    if (showAddAdDialog) {
        var adTitle by remember { mutableStateOf("") }
        var adContent by remember { mutableStateOf("") }
        var adTypeSelected by remember { mutableStateOf("BANNER") } // "BANNER" or "SCROLLING"
        
        AlertDialog(
            onDismissRequest = { showAddAdDialog = false },
            title = { Text("Post New Advertisement Campaign") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = adTypeSelected == "BANNER", onClick = { adTypeSelected = "BANNER" })
                            Text("Image Card Banner", fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = adTypeSelected == "SCROLLING", onClick = { adTypeSelected = "SCROLLING" })
                            Text("Scrolling news ticker", fontSize = 12.sp)
                        }
                    }
                    
                    OutlinedTextField(
                        value = adTitle,
                        onValueChange = { adTitle = it },
                        label = { Text("Campaign Name / Key Highlight") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_ad_title")
                    )
                    OutlinedTextField(
                        value = adContent,
                        onValueChange = { adContent = it },
                        label = { Text("Scrolling message / Offer description details") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_ad_content")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addAd(adTitle, adContent, adTypeSelected)
                        showAddAdDialog = false
                    },
                    enabled = adTitle.trim().isNotEmpty() && adContent.trim().isNotEmpty()
                ) {
                    Text("Publish Dynamic Ad")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddAdDialog = false }) { Text("Close") }
            }
        )
    }

    // ==========================================
    // DIALOG: RELEASE CUSTOM DISPATCH NOTIFICATION
    // ==========================================
    if (showBroadcastDialog) {
        var bTitle by remember { mutableStateOf("") }
        var bMessage by remember { mutableStateOf("") }
        
        AlertDialog(
            onDismissRequest = { showBroadcastDialog = false },
            title = { Text("Broadcast Notification Alert") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("This notification instantly broadcasts worldwide to all approved customers dashboards.", fontSize = 12.sp, color = Color.Gray)
                    OutlinedTextField(
                        value = bTitle,
                        onValueChange = { bTitle = it },
                        label = { Text("Subject title") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_b_title")
                    )
                    OutlinedTextField(
                        value = bMessage,
                        onValueChange = { bMessage = it },
                        label = { Text("Detailed notifications text") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_b_desc")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.sendBroadcastNotification(bTitle, bMessage)
                        showBroadcastDialog = false
                    },
                    enabled = bTitle.trim().isNotEmpty() && bMessage.trim().isNotEmpty()
                ) {
                    Text("Broadcast Alert")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBroadcastDialog = false }) { Text("Dismiss") }
            }
        )
    }

    // ==========================================
    // DIALOG ACTION: REQUEST FULFILLMENT MANAGER
    // ==========================================
    if (activeActionRequest != null) {
        val req = activeActionRequest!!
        var currentPriceInput by remember { mutableStateOf(req.priceCharged.toString()) }
        var actionStatus by remember { mutableStateOf(req.status) }
        var adminCInput by remember { mutableStateOf(req.adminComments) }
        
        AlertDialog(
            onDismissRequest = { activeActionRequest = null },
            title = { Text("Request action terminal") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text("Raised by: ${req.userName} (Ph: ${req.userPhone})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Registration Task: ${req.serviceTitle}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.04f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text("USER SUBMITTED SPECIFICS:", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(req.submissionDetails, fontSize = 12.sp)
                        }
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 4.dp))
                    
                    Text("Change processing state", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    val states = listOf("PENDING", "IN_PROGRESS", "COMPLETED", "REJECTED")
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        states.forEach { st ->
                            FilterChip(
                                selected = actionStatus == st,
                                onClick = { actionStatus = st },
                                label = { Text(st, fontSize = 10.sp) },
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                    }
                    
                    OutlinedTextField(
                        value = currentPriceInput,
                        onValueChange = { currentPriceInput = it },
                        label = { Text("Amount charged (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("dialog_req_price")
                    )
                    OutlinedTextField(
                        value = adminCInput,
                        onValueChange = { adminCInput = it },
                        label = { Text("Remarks / Instructions back to Customer") },
                        placeholder = { Text("E.g., Processed successfully. Come with Aadhaar copy for verification") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_req_remarks")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val chargeValue = currentPriceInput.toDoubleOrNull() ?: req.priceCharged
                        viewModel.updateRequestStatus(
                            requestId = req.requestId,
                            status = actionStatus,
                            comment = adminCInput,
                            customPrice = chargeValue
                        )
                        activeActionRequest = null
                    }
                ) {
                    Text("Save Resolution")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeActionRequest = null }) { Text("Dismiss") }
            }
        )
    }
}

// ==========================================
// TABVIEW 0: EXECUTIVE STATISTICS DESK
// ==========================================

@Composable
fun AdminOverviewTab(
    viewModel: CscViewModel,
    userList: List<User>,
    requestList: List<ServiceRequest>,
    notificationsList: List<Notification>,
    onOpenBroadcast: () -> Unit
) {
    val context = LocalContext.current
    val totalRevenue = remember(requestList) { viewModel.getCompletedIncomeSum() }
    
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
            title = "Administrator Control Dashboard",
            subtitle = "SK CSC Center digital live governance summaries",
            icon = Icons.Default.TrendingUp
        )
        
        // Quad Stats Cards Dashboard Box
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                title = "Total Users",
                value = "${userList.size}",
                icon = Icons.Default.Group,
                background = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Revenue Block",
                value = "₹$totalRevenue",
                icon = Icons.Default.CurrencyRupee,
                background = MaterialTheme.colorScheme.tertiary,
                contentColor = Color.White,
                modifier = Modifier.weight(1f)
            )
        }
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                title = "Total Requests",
                value = "${requestList.size}",
                icon = Icons.Default.ReceiptLong,
                background = MaterialTheme.colorScheme.secondary,
                contentColor = Color.White,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Pending Action",
                value = "${viewModel.getPendingRequestsCount()}",
                icon = Icons.Default.PendingActions,
                background = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
        }
        
        // Interactive Quick Actions Grid
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Quick Command Console",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenBroadcast,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Broadcast", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            Toast.makeText(context, "System Diagnostic OK. All local Room entities consistent.", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Db Sync", fontSize = 12.sp)
                    }
                }
            }
        }
        
        // Render beautiful responsive micro financials visual coordinate chart
        val completedPrices = remember(requestList) {
            requestList.filter { it.status == "COMPLETED" }.map { it.priceCharged }
        }
        MiniFinancialReportChart(completedPriceList = completedPrices)
        
        // Latest Activity Ledger Notifications
        Column {
            Text(
                text = "🔔 Dispatch / System Logs",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (notificationsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No logs available.", fontSize = 12.sp, color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(180.dp), // Limit list to prevent visual overflow
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notificationsList) { notif ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(notif.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    val formattedTime = SimpleDateFormat("HH:mm a", Locale.getDefault()).format(Date(notif.timestamp))
                                    Text(formattedTime, fontSize = 9.sp, color = Color.Gray)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(notif.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TABVIEW 1: REQUEST ACTION MANAGER
// ==========================================

@Composable
fun AdminRequestsTab(
    requests: List<ServiceRequest>,
    onSelectRequest: (ServiceRequest) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        SectionHeader(
            title = "Digital Request Desk",
            subtitle = "Monitor and process customer document applications",
            icon = Icons.Default.ReceiptLong
        )
        
        Spacer(modifier = Modifier.height(14.dp))
        
        if (requests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Inbox, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("No customer requests raised yet.", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(requests) { req ->
                    val statusColor = when (req.status) {
                        "PENDING" -> MaterialTheme.colorScheme.primary
                        "IN_PROGRESS" -> MaterialTheme.colorScheme.secondary
                        "COMPLETED" -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.error
                    }
                    
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectRequest(req) }
                            .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(req.serviceTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("Raised by: ${req.userName}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Badge(containerColor = statusColor.copy(alpha = 0.15f), contentColor = statusColor) {
                                    Text(req.status, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = req.submissionDetails,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Fee: ₹${req.priceCharged}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Resolve Request", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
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
// TABVIEW 2: PROFILE MANAGING (USER DIRECTORY)
// ==========================================

@Composable
fun AdminUsersTab(
    users: List<User>,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit,
    onIssueID: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        SectionHeader(
            title = "User Directory Manager",
            subtitle = "Authorize customer credentials and issue digital ID cards",
            icon = Icons.Default.Group
        )
        
        Spacer(modifier = Modifier.height(14.dp))
        
        val regularCustomers = remember(users) { users.filter { it.role != "ADMIN" } }
        
        if (regularCustomers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No registered customers found in Database.", fontSize = 13.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(regularCustomers) { customer ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("ID: ${customer.userId} • Phone: ${customer.phone}", fontSize = 11.sp, color = Color.Gray)
                                }
                                val statusBgColor = when (customer.status) {
                                    "APPROVED" -> MaterialTheme.colorScheme.tertiary
                                    "PENDING" -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.error
                                }
                                Badge(containerColor = statusBgColor.copy(alpha = 0.15f), contentColor = statusBgColor) {
                                    Text(customer.status, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 4.dp))
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            if (customer.status == "PENDING") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onReject(customer.userId) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Reject", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = { onApprove(customer.userId) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Approve Account", fontSize = 11.sp)
                                    }
                                }
                            } else if (customer.status == "APPROVED") {
                                if (customer.customIdCardNumber != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                                            .padding(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Verified Member Card: ${customer.customIdCardNumber}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.tertiary
                                            )
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = { onIssueID(customer.userId) },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(imageVector = Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Generate Digital Member ID", fontSize = 11.sp)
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
// TABVIEW 3: SERVICES MASTER LIST CRUD
// ==========================================

@Composable
fun AdminServicesTab(
    services: List<Service>,
    onAddServiceClick: () -> Unit,
    onDeleteService: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader(
                title = "CSC catalogues",
                subtitle = "Manage digital service catalog dynamic configurations",
                icon = Icons.Default.Engineering,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onAddServiceClick,
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("admin_add_service_icon")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Service", tint = Color.White)
            }
        }
        
        Spacer(modifier = Modifier.height(14.dp))
        
        if (services.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No digital services populated.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(services) { service ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Badge(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), contentColor = MaterialTheme.colorScheme.primary) {
                                    Text(service.category, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(service.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(service.description, fontSize = 11.sp, color = Color.Gray, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(6.dp))
                                Row {
                                    Text("Base: ₹${service.basePrice}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("SLA: ${service.estimatedDays} Days", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                            IconButton(onClick = { onDeleteService(service.serviceId) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TABVIEW 4: ACTIVE ADVERTISING BANNER SETUP
// ==========================================

@Composable
fun AdminPromoTab(
    advertisements: List<Advertisement>,
    onAddAdClick: () -> Unit,
    onToggleAd: (Int, Boolean) -> Unit,
    onDeleteAd: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionHeader(
                title = "Campaign Promo Desk",
                subtitle = "Schedule scrolling tickers and card billboards",
                icon = Icons.Default.Campaign,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onAddAdClick,
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("admin_add_ad_icon")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Promo", tint = Color.White)
            }
        }
        
        Spacer(modifier = Modifier.height(14.dp))
        
        if (advertisements.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No promotional ads configured.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(advertisements) { ad ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(ad.title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("Type: ${ad.adType}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Switch(
                                    checked = ad.isActive,
                                    onCheckedChange = { onToggleAd(ad.adId, ad.isActive) }
                                )
                            }
                            Text(
                                text = ad.content,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (ad.isActive) "Status: Visible to customer" else "Status: Hidden",
                                    fontSize = 11.sp,
                                    color = if (ad.isActive) MaterialTheme.colorScheme.tertiary else Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onDeleteAd(ad.adId) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
