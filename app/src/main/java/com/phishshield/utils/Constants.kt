package com.phishshield.utils

object Constants {

    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/"
    const val GEMINI_MODEL = "gemini-2.5-flash"

    const val USERS_COLLECTION = "users"
    const val SCANS_COLLECTION = "scans"

    const val PHISHING_ANALYSIS_PROMPT = """
Return ONLY a single-line valid JSON object. No markdown. No explanation.
{"riskScore":0,"label":"Safe|Suspicious|Phishing","reasons":["r1","r2"]}
"""
}