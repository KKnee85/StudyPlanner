
package com.swe.studyplanner

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.swe.studyplanner.model.Account
import java.io.File

class AccountManager {

    // Store accounts separately from planner information.
    private val accountsFile = File(
        System.getProperty("user.home"),
        ".studyplanner_accounts.json"
    )

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    // Gson needs a type token to deserialize a list of accounts.
    private val accountListType =
        object : TypeToken<List<Account>>() {}.type

    init {
        createDefaultAccount()
    }
    // Load accounts from JSON, or return an empty list.
    private fun loadAccounts(): List<Account> {
        if (!accountsFile.exists()) {
            return emptyList()
        }
        val json = accountsFile.readText()
        if (json.isBlank()) {
            return emptyList()
        }
        return gson.fromJson<List<Account>>(json, accountListType)
            ?: emptyList()
    }

    // Save the current account list to JSON.
    private fun saveAccounts(accounts: List<Account>) {
        accountsFile.parentFile?.mkdirs()

        accountsFile.writeText(
            gson.toJson(accounts)
        )
    }

    // Create a new account.
    // Returns null on success, or an error message on failure.
    fun createAccount(username: String, password: String): String? {

        val cleanUsername = username.trim()

        if (cleanUsername.length < 3) {
            return "Username must be at least 3 characters."
        }

        if (password.length < 5) {
            return "Password must be at least 5 characters."
        }

        val accounts = loadAccounts()

        // Prevent duplicate usernames, ignoring capitalization.
        if (accounts.any {
                it.username.equals(cleanUsername, ignoreCase = true)
            }) {
            return "That username is already taken."
        }

        // Generate a new password hash and random salt.
        val (hash, salt) = PasswordHasher.hashPassword(password)

        val newAccount = Account(
            id = (accounts.maxOfOrNull { it.id } ?: 0) + 1,
            username = cleanUsername,
            passwordHash = hash,
            salt = salt,
            iterations = 600000
        )

        saveAccounts(accounts + newAccount)

        return null
    }

    // Check whether the supplied login credentials are valid.
    fun login(username: String, password: String): Account? {

        val account = loadAccounts().firstOrNull {
            it.username.equals(username.trim(), ignoreCase = true)
        } ?: return null

         val valid = PasswordHasher.verifyPassword(
            password = password,
            storedHash = account.passwordHash,
            storedSalt = account.salt,
            iterations = account.iterations
        )
        
        return if (valid) account else null
    }
    
    fun createDefaultAccount() {
        val accounts = loadAccounts()

        // Don't create another Admin account if one already exists.
        if (accounts.any {
            it.username.equals("Admin", ignoreCase = true)
        }) {
        return
        }
        createAccount("Admin", "admin")
    }
    
    fun findAccount(username: String): Account? {
        return loadAccounts().firstOrNull {
            it.username.equals(username.trim(), ignoreCase = true)
        }
    }
}
