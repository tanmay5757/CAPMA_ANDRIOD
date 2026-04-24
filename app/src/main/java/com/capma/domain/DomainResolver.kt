package com.capma.domain

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.util.concurrent.ConcurrentHashMap

object DomainResolver {

    private val cache = ConcurrentHashMap<String, String>()

    suspend fun resolve(ip: String): String? {
        cache[ip]?.let { return it }

        return withContext(Dispatchers.IO) {
            try {
                val host = InetAddress.getByName(ip).hostName
                cache[ip] = host
                host
            } catch (e: Exception) {
                null
            }
        }
    }
}