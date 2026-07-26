package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class InquiryStatus(val displayName: String, val stepIndex: Int) {
    NEW("New Inquiry", 0),
    QUALIFIED("Qualified", 1),
    PROPOSAL_SENT("Proposal Sent", 2),
    TECH_REVIEW("Technical Review", 3),
    NEGOTIATION("In Negotiation", 4),
    WON("Deal Won", 5),
    LOST("Deal Lost", 6),
    ON_HOLD("On Hold", 7)
}

enum class InquiryPriority(val displayName: String) {
    URGENT("Urgent VIP"),
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

enum class InquirySource(val displayName: String) {
    INDIVIDUAL_PERSON("Individual Person"),
    HVAC_CONTRACTOR("HVAC Contractor"),
    DIRECT_CLIENT("Direct Client"),
    SITE_SURVEY("Site Survey"),
    GC_CONSULTANT("GC / Consultant"),
    OTHER("Other")
}

enum class ValueRangeFilter(val displayName: String) {
    HIGH_VALUE("High Value (≥ ₹10L)"),
    MID_VALUE("Mid Value (₹2L - ₹10L)"),
    MICRO_VALUE("Micro (< ₹2L)")
}

enum class SortOrder(val displayName: String) {
    UPDATED_DESC("Recently Updated"),
    VALUE_DESC("Highest Value First"),
    VALUE_ASC("Lowest Value First"),
    TITLE_ASC("Project Title (A-Z)")
}

@Entity(tableName = "inquiries")
data class Inquiry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val clientName: String,
    val projectType: String = "Commercial",
    val estimatedValue: Double = 0.0,
    val location: String = "",
    val status: InquiryStatus = InquiryStatus.NEW,
    val priority: InquiryPriority = InquiryPriority.MEDIUM,
    val inquirySource: InquirySource = InquirySource.DIRECT_CLIENT,
    
    // Key Stakeholders required for Sales Professionals
    val referrerName: String = "",
    val referrerPhone: String = "",
    val referrerEmail: String = "",

    val hvacCompany: String = "",
    val hvacContact: String = "",
    val hvacPhone: String = "",
    val hvacEmail: String = "",

    val gcCompany: String = "",
    val gcContact: String = "",
    val gcPhone: String = "",
    val gcEmail: String = "",
    
    val consultantCompany: String = "",
    val consultantContact: String = "",
    val consultantPhone: String = "",
    val consultantEmail: String = "",
    
    val subContractorCompany: String = "",
    val subContractorContact: String = "",
    val subContractorPhone: String = "",
    val subContractorEmail: String = "",
    
    val pmcCompany: String = "",
    val pmcContact: String = "",
    val pmcPhone: String = "",
    val pmcEmail: String = "",
    
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val nextFollowUpDate: Long? = null,
    val notes: String = ""
)
