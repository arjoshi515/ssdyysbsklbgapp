package com.shreeramarchakaru.ssdyysbsklbgapp.data.repository


import androidx.lifecycle.LiveData
import com.shreeramarchakaru.ssdyysbsklbgapp.data.database.JapaDao
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.*
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class JapaRepository(private val japaDao: JapaDao) {

    // User operations
    suspend fun loginUser(name: String, mobileNumber: String): User {
        return withContext(Dispatchers.IO) {
            try {
                LogUtils.logE("JapaRepository", "Attempting to login user: $name")

                // First logout all users
                japaDao.logoutAllUsers()
                LogUtils.logE("JapaRepository", "Logged out all existing users")

                // Create new user
                val user = User(
                    name = name.trim(),
                    mobileNumber = mobileNumber.trim(),
                    isLoggedIn = true
                )

                // Insert user and get ID
                val userId = japaDao.insertUser(user)
                LogUtils.logE("JapaRepository", "User inserted with ID: $userId")

                // Return user with ID
                user.copy(id = userId)
            } catch (e: Exception) {
                LogUtils.logException(e)
                throw Exception("Failed to create user: ${e.message}")
            }
        }
    }

    suspend fun getLoggedInUser(): User? {
        return withContext(Dispatchers.IO) {
            try {
                japaDao.getLoggedInUser()
            } catch (e: Exception) {
                LogUtils.logException(e)
                null
            }
        }
    }

    suspend fun logout() {
        withContext(Dispatchers.IO) {
            try {
                japaDao.logoutAllUsers()
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    // Japa operations
    suspend fun addJapa(japa: Japa): Long {
        return withContext(Dispatchers.IO) {
            try {
                japaDao.insertJapa(japa)
            } catch (e: Exception) {
                LogUtils.logException(e)
                throw Exception("Failed to add japa: ${e.message}")
            }
        }
    }
    fun getAllJapas(): LiveData<List<Japa>> = japaDao.getAllJapas()

    fun getJapasByCategory(categoryId: String): LiveData<List<Japa>> =
        japaDao.getJapasByCategory(categoryId)

    suspend fun getIdleCatalogJapaForCategory(categoryId: String): Japa? =
        withContext(Dispatchers.IO) {
            try {
                japaDao.getIdleCatalogJapaForCategory(categoryId)
            } catch (e: Exception) {
                LogUtils.logException(e)
                null
            }
        }

    suspend fun updateJapaCount(japaId: Long, count: Int) {
        withContext(Dispatchers.IO) {
            try {
                japaDao.updateJapaCount(japaId, count, System.currentTimeMillis())
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    suspend fun getJapaById(japaId: Long): Japa? {
        return withContext(Dispatchers.IO) {
            try {
                japaDao.getJapaById(japaId)
            } catch (e: Exception) {
                LogUtils.logException(e)
                null
            }
        }
    }

    suspend fun markJapaAsStarted(japaId: Long) {
        withContext(Dispatchers.IO) {
            try {
                japaDao.updateJapaStarted(japaId, true, System.currentTimeMillis())
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    suspend fun markJapaAsCompleted(japaId: Long) {
        withContext(Dispatchers.IO) {
            try {
                japaDao.updateJapaCompleted(japaId, true, System.currentTimeMillis(), System.currentTimeMillis())
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    // Session operations
    suspend fun startJapaSession(japaId: Long): Long {
        return withContext(Dispatchers.IO) {
            try {
                val session = JapaSession(
                    japaId = japaId,
                    sessionCount = 0,
                    startTime = System.currentTimeMillis()
                )
                japaDao.insertJapaSession(session)
            } catch (e: Exception) {
                LogUtils.logException(e)
                0L
            }
        }
    }

    suspend fun updateJapaSession(session: JapaSession) {
        withContext(Dispatchers.IO) {
            try {
                japaDao.updateJapaSession(session)
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    suspend fun getActiveSession(): JapaSession? {
        return withContext(Dispatchers.IO) {
            try {
                japaDao.getActiveSession()
            } catch (e: Exception) {
                LogUtils.logException(e)
                null
            }
        }
    }

    // Settings operations
    suspend fun getJapaIncrement(): Int {
        return withContext(Dispatchers.IO) {
            try {
                japaDao.getSettingValue("japa_increment")?.toIntOrNull() ?: 10
            } catch (e: Exception) {
                LogUtils.logException(e)
                10
            }
        }
    }

    suspend fun setJapaIncrement(increment: Int) {
        withContext(Dispatchers.IO) {
            try {
                japaDao.insertSetting(AppSettings("japa_increment", increment.toString()))
            } catch (e: Exception) {
                LogUtils.logException(e)
            }
        }
    }

    suspend fun getScreenTimeout(): Long {
        return withContext(Dispatchers.IO) {
            try {
                japaDao.getSettingValue("screen_timeout")?.toLongOrNull() ?: 120000L
            } catch (e: Exception) {
                LogUtils.logException(e)
                120000L
            }
        }
    }

    suspend fun updateJapa(japa: Japa) {
        withContext(Dispatchers.IO) {
            try {
                japaDao.updateJapa(japa)
            } catch (e: Exception) {
                LogUtils.logException(e)
                throw Exception("Failed to update japa: ${e.message}")
            }
        }
    }
}