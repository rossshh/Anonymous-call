package com.rosssh.anonymous.data.model

data class ReportRequest(
    val reporterSessionId: String,
    val reportedSessionId: String,
    val roomName: String,
    val reason: String
)
