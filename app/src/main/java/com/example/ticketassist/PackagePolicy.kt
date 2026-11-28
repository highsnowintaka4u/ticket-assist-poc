package com.example.ticketassist

/** 自動入力の提供先を自アプリに限定する。 */
class PackagePolicy(private val allowedPackage: String) {
    fun isAllowed(requestingPackage: String?): Boolean =
        requestingPackage != null && requestingPackage == allowedPackage
}
