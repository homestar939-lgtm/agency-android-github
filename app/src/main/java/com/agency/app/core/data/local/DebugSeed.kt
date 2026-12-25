package com.agency.app.core.data.local

import com.agency.app.BuildConfig
import com.agency.app.core.data.local.dao.UserDao
import com.agency.app.core.data.local.entity.UserEntity
import com.agency.app.core.domain.model.UserRole
import com.agency.app.core.util.PasswordHasher

/** Local sample accounts for debug builds only. Never writes these in release builds. */
object DebugSeed {
    private data class SeedAccount(
        val id: String,
        val username: String,
        val password: String,
        val displayName: String,
        val role: UserRole,
        val phone: String,
    )

    private val accounts = listOf(
        SeedAccount("dbg-admin", "admin", "Admin@2026", "مدير الوكالة", UserRole.ADMIN, "07700000001"),
        SeedAccount("dbg-warehouse", "warehouse", "Store@2026", "أمين المخزن", UserRole.WAREHOUSE, "07700000002"),
        SeedAccount("dbg-buyer", "buyer", "Buyer@2026", "مشتري تجريبي", UserRole.BUYER, "07700000003"),
        SeedAccount("dbg-cashier", "cashier", "Cash@2026", "أمين الصندوق", UserRole.CASHIER, "07700000004"),
        SeedAccount("dbg-accountant", "accountant", "Acct@2026", "المحاسب المالي", UserRole.ACCOUNTANT, "07700000005"),
    )

    suspend fun ensureDebugUsers(userDao: UserDao) {
        if (!BuildConfig.DEBUG) return
        val now = System.currentTimeMillis()
        accounts.forEach { account ->
            if (userDao.findByUsername(account.username) == null) {
                userDao.upsert(
                    UserEntity(
                        id = account.id,
                        username = account.username,
                        passwordHash = PasswordHasher.hash(account.password),
                        displayName = account.displayName,
                        role = account.role.name,
                        phone = account.phone,
                        isActive = true,
                        buyerId = null,
                        createdAt = now,
                        lastLoginAt = null,
                    ),
                )
            }
        }
    }
}
