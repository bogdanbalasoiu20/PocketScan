package com.example.pocketscan.core.permissions

interface PermissionManager {
    /**
     * Cere și returnează rezultatul pentru permisiunea CAMEREI.
     * NU aruncă excepții; întoarce false dacă userul refuză.
     */
    suspend fun ensureCameraPermission():Boolean
}