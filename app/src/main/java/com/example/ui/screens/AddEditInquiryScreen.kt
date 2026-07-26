package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Architecture
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.InquiryPriority
import com.example.data.model.InquirySource
import com.example.data.model.InquiryStatus
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoyalBlue
import com.example.ui.viewmodel.SalesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditInquiryScreen(
    viewModel: SalesViewModel,
    onBackClick: () -> Unit,
    inquiryId: Long = -1L,
    modifier: Modifier = Modifier
) {
    val isEditing = inquiryId > 0L

    var title by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var projectType by remember { mutableStateOf("Commercial") }
    var valueText by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(InquiryPriority.HIGH) }
    var inquirySource by remember { mutableStateOf(InquirySource.DIRECT_CLIENT) }
    var status by remember { mutableStateOf(InquiryStatus.NEW) }
    var statusDropdownExpanded by remember { mutableStateOf(false) }

    // Referrer Info
    var referrerName by remember { mutableStateOf("") }
    var referrerPhone by remember { mutableStateOf("") }
    var referrerEmail by remember { mutableStateOf("") }

    // HVAC Contractor Info
    var hvacCompany by remember { mutableStateOf("") }
    var hvacContact by remember { mutableStateOf("") }
    var hvacPhone by remember { mutableStateOf("") }
    var hvacEmail by remember { mutableStateOf("") }

    // GC Info
    var gcCompany by remember { mutableStateOf("") }
    var gcContact by remember { mutableStateOf("") }
    var gcPhone by remember { mutableStateOf("") }
    var gcEmail by remember { mutableStateOf("") }

    // Consultant Info
    var consultantCompany by remember { mutableStateOf("") }
    var consultantContact by remember { mutableStateOf("") }
    var consultantPhone by remember { mutableStateOf("") }
    var consultantEmail by remember { mutableStateOf("") }

    // Sub-Contractor Info
    var subContractorCompany by remember { mutableStateOf("") }
    var subContractorContact by remember { mutableStateOf("") }
    var subContractorPhone by remember { mutableStateOf("") }
    var subContractorEmail by remember { mutableStateOf("") }

    // PMC Info
    var pmcCompany by remember { mutableStateOf("") }
    var pmcContact by remember { mutableStateOf("") }
    var pmcPhone by remember { mutableStateOf("") }
    var pmcEmail by remember { mutableStateOf("") }

    var notes by remember { mutableStateOf("") }

    if (isEditing) {
        val inquiryState by viewModel.selectedInquiry.collectAsStateWithLifecycle()
        LaunchedEffect(inquiryId) {
            viewModel.selectInquiry(inquiryId)
        }
        LaunchedEffect(inquiryState) {
            inquiryState?.let { inq ->
                title = inq.title
                clientName = inq.clientName
                projectType = inq.projectType
                valueText = if (inq.estimatedValue > 0) inq.estimatedValue.toLong().toString() else ""
                location = inq.location
                priority = inq.priority
                inquirySource = inq.inquirySource
                status = inq.status
                referrerName = inq.referrerName
                referrerPhone = inq.referrerPhone
                referrerEmail = inq.referrerEmail
                hvacCompany = inq.hvacCompany
                hvacContact = inq.hvacContact
                hvacPhone = inq.hvacPhone
                hvacEmail = inq.hvacEmail
                gcCompany = inq.gcCompany
                gcContact = inq.gcContact
                gcPhone = inq.gcPhone
                gcEmail = inq.gcEmail
                consultantCompany = inq.consultantCompany
                consultantContact = inq.consultantContact
                consultantPhone = inq.consultantPhone
                consultantEmail = inq.consultantEmail
                subContractorCompany = inq.subContractorCompany
                subContractorContact = inq.subContractorContact
                subContractorPhone = inq.subContractorPhone
                subContractorEmail = inq.subContractorEmail
                pmcCompany = inq.pmcCompany
                pmcContact = inq.pmcContact
                pmcPhone = inq.pmcPhone
                pmcEmail = inq.pmcEmail
                notes = inq.notes
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Inquiry" else "New Sales Inquiry", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            Button(
                onClick = {
                    if (title.isNotBlank() && clientName.isNotBlank()) {
                        if (isEditing) {
                            viewModel.updateInquiry(
                                id = inquiryId,
                                title = title,
                                clientName = clientName,
                                projectType = projectType,
                                value = valueText.toDoubleOrNull() ?: 0.0,
                                location = location,
                                status = status,
                                priority = priority,
                                inquirySource = inquirySource,
                                referrerName = referrerName,
                                referrerPhone = referrerPhone,
                                referrerEmail = referrerEmail,
                                hvacCompany = hvacCompany,
                                hvacContact = hvacContact,
                                hvacPhone = hvacPhone,
                                hvacEmail = hvacEmail,
                                gcCompany = gcCompany,
                                gcContact = gcContact,
                                gcPhone = gcPhone,
                                gcEmail = gcEmail,
                                consultantCompany = consultantCompany,
                                consultantContact = consultantContact,
                                consultantPhone = consultantPhone,
                                consultantEmail = consultantEmail,
                                subContractorCompany = subContractorCompany,
                                subContractorContact = subContractorContact,
                                subContractorPhone = subContractorPhone,
                                subContractorEmail = subContractorEmail,
                                pmcCompany = pmcCompany,
                                pmcContact = pmcContact,
                                pmcPhone = pmcPhone,
                                pmcEmail = pmcEmail,
                                notes = notes
                            )
                        } else {
                            viewModel.addInquiry(
                                title = title,
                                clientName = clientName,
                                projectType = projectType,
                                value = valueText.toDoubleOrNull() ?: 0.0,
                                location = location,
                                priority = priority,
                                inquirySource = inquirySource,
                                referrerName = referrerName,
                                referrerPhone = referrerPhone,
                                referrerEmail = referrerEmail,
                                hvacCompany = hvacCompany,
                                hvacContact = hvacContact,
                                hvacPhone = hvacPhone,
                                hvacEmail = hvacEmail,
                                gcCompany = gcCompany,
                                gcContact = gcContact,
                                gcPhone = gcPhone,
                                gcEmail = gcEmail,
                                consultantCompany = consultantCompany,
                                consultantContact = consultantContact,
                                consultantPhone = consultantPhone,
                                consultantEmail = consultantEmail,
                                subContractorCompany = subContractorCompany,
                                subContractorContact = subContractorContact,
                                subContractorPhone = subContractorPhone,
                                subContractorEmail = subContractorEmail,
                                pmcCompany = pmcCompany,
                                pmcContact = pmcContact,
                                pmcPhone = pmcPhone,
                                pmcEmail = pmcEmail,
                                notes = notes
                            )
                        }
                        onBackClick()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp)
                    .testTag("save_inquiry_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CyanAccent),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isEditing) "Save Inquiry Changes" else "Register Inquiry & Create Leads",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Basic Inquiry Details
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "1. Inquiry Overview",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary
                        )

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Project / Inquiry Title *") },
                            placeholder = { Text("e.g. City Plaza Glass Facade & Glazing") },
                            modifier = Modifier.fillMaxWidth().testTag("inquiry_title_field"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = clientName,
                                onValueChange = { clientName = it },
                                label = { Text("Client / Developer *") },
                                modifier = Modifier.weight(1f).testTag("inquiry_client_field"),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = valueText,
                                onValueChange = { valueText = it },
                                label = { Text("Est. Value (₹)") },
                                placeholder = { Text("500000") },
                                modifier = Modifier.weight(1f).testTag("inquiry_value_field"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        if (isEditing) {
                            Column {
                                Text("Pipeline Stage / Status", style = MaterialTheme.typography.labelSmall)
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { statusDropdownExpanded = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = status.displayName,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                DropdownMenu(
                                    expanded = statusDropdownExpanded,
                                    onDismissRequest = { statusDropdownExpanded = false }
                                ) {
                                    InquiryStatus.entries.forEach { s ->
                                        DropdownMenuItem(
                                            text = { Text(s.displayName) },
                                            onClick = {
                                                status = s
                                                statusDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = projectType,
                                onValueChange = { projectType = it },
                                label = { Text("Project Sector/Type") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = location,
                                onValueChange = { location = it },
                                label = { Text("Location / Site Address") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Column {
                            Text("Deal Priority Tag", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                InquiryPriority.entries.forEach { p ->
                                    val color: Color = when (p) {
                                        InquiryPriority.URGENT -> Color(0xFF9C27B0)
                                        InquiryPriority.HIGH -> CrimsonRed
                                        InquiryPriority.MEDIUM -> AmberGold
                                        InquiryPriority.LOW -> EmeraldGreen
                                    }
                                    val prefix: String = when (p) {
                                        InquiryPriority.URGENT -> "🔥 "
                                        InquiryPriority.HIGH -> "🔴 "
                                        InquiryPriority.MEDIUM -> "🟡 "
                                        InquiryPriority.LOW -> "🟢 "
                                    }
                                    val isSelected = priority == p
                                    Button(
                                        onClick = { priority = p },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) color else color.copy(alpha = 0.1f)
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f).testTag("priority_tag_button_${p.name}"),
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "$prefix${p.displayName}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 11.sp
                                            ),
                                            color = if (isSelected) Color.White else color,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Column {
                            Text("Generated From / Source", style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    InquirySource.entries.take(3).forEach { src ->
                                        Button(
                                            onClick = { inquirySource = src },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (inquirySource == src) RoyalBlue else MaterialTheme.colorScheme.surfaceVariant
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1f).testTag("source_button_${src.name}")
                                        ) {
                                            Text(
                                                src.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (inquirySource == src) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    InquirySource.entries.drop(3).forEach { src ->
                                        Button(
                                            onClick = { inquirySource = src },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (inquirySource == src) RoyalBlue else MaterialTheme.colorScheme.surfaceVariant
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(1f).testTag("source_button_${src.name}")
                                        ) {
                                            Text(
                                                src.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (inquirySource == src) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Inquiry Brought By (Individual Person)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = EmeraldGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("2. Inquiry Brought By (Individual Person)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        OutlinedTextField(
                            value = referrerName,
                            onValueChange = { referrerName = it },
                            label = { Text("Person Name (Who brought the inquiry)") },
                            placeholder = { Text("e.g. Rahul Sharma") },
                            modifier = Modifier.fillMaxWidth().testTag("referrer_name_field"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = referrerPhone,
                                onValueChange = { referrerPhone = it },
                                label = { Text("Phone Number") },
                                modifier = Modifier.weight(1f).testTag("referrer_phone_field"),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = referrerEmail,
                                onValueChange = { referrerEmail = it },
                                label = { Text("Email Address") },
                                modifier = Modifier.weight(1f).testTag("referrer_email_field"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Section 3: HVAC Contractor
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Business, contentDescription = null, tint = CyanAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("3. HVAC Contractor", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        OutlinedTextField(
                            value = hvacCompany,
                            onValueChange = { hvacCompany = it },
                            label = { Text("HVAC Company Name") },
                            placeholder = { Text("e.g. Voltas / Blue Star Contractor") },
                            modifier = Modifier.fillMaxWidth().testTag("hvac_company_field"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = hvacContact,
                                onValueChange = { hvacContact = it },
                                label = { Text("Contact Person") },
                                modifier = Modifier.weight(1f).testTag("hvac_contact_field"),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = hvacPhone,
                                onValueChange = { hvacPhone = it },
                                label = { Text("Phone Number") },
                                modifier = Modifier.weight(1f).testTag("hvac_phone_field"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        OutlinedTextField(
                            value = hvacEmail,
                            onValueChange = { hvacEmail = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth().testTag("hvac_email_field"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Section 4: General Contractor (GC)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Engineering, contentDescription = null, tint = RoyalBlue)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("4. General Contractor (GC)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        OutlinedTextField(
                            value = gcCompany,
                            onValueChange = { gcCompany = it },
                            label = { Text("GC Company Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = gcContact,
                                onValueChange = { gcContact = it },
                                label = { Text("Contact Person") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = gcPhone,
                                onValueChange = { gcPhone = it },
                                label = { Text("Phone Number") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Section 3: Project Management Consultant (PMC)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.SupervisorAccount, contentDescription = null, tint = CyanAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("3. Project Management Consultant (PMC)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        OutlinedTextField(
                            value = pmcCompany,
                            onValueChange = { pmcCompany = it },
                            label = { Text("PMC Firm Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = pmcContact,
                                onValueChange = { pmcContact = it },
                                label = { Text("PMC Lead Contact") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = pmcPhone,
                                onValueChange = { pmcPhone = it },
                                label = { Text("Phone") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Section 4: Consultants & Sub-Contractor
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Architecture, contentDescription = null, tint = NavyPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("4. Design Consultant & Sub-Contractor", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }

                        OutlinedTextField(
                            value = consultantCompany,
                            onValueChange = { consultantCompany = it },
                            label = { Text("Consultant Firm (Architectural/MEP/Structural)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = subContractorCompany,
                            onValueChange = { subContractorCompany = it },
                            label = { Text("Sub-Contractor / Specialist Works") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Scope Notes / Remarks") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            minLines = 2
                        )
                    }
                }
            }
        }
    }
}
