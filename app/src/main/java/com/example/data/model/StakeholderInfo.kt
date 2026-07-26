package com.example.data.model

enum class StakeholderCategory(val abbreviation: String, val fullName: String, val roleDescription: String) {
    GC("GC", "General Contractor", "Executes main construction & procurement"),
    HVAC("HVAC", "HVAC Contractor", "Specialist heating, ventilation & air conditioning contractor"),
    INDIVIDUAL("Referrer", "Inquiry Referrer", "Individual person who brought or referred the inquiry"),
    CONSULTANT("Consultant", "Design & Technical Consultant", "Architectural, Structural, MEP specs"),
    CONTRACTOR("Contractor", "Specialist / Sub-Contractor", "Specialized site execution & trade works"),
    PMC("PMC", "Project Management Consultant", "Project oversight, approvals & timeline management")
}

data class StakeholderDirectoryItem(
    val category: StakeholderCategory,
    val companyName: String,
    val contactPerson: String,
    val phone: String,
    val email: String,
    val relatedInquiriesCount: Int,
    val lastInquiryTitle: String
)
