package com.max.ai

import android.content.Context
import android.util.Log

/**
 * Elite Core: The unified native engine manager for Max.
 * Handles the safe initialization and memory lifecycle of NexaSDK models.
 */
class NexaEngine private constructor(private val context: Context) {
    
    val tag = "Max_NexaEngine"
    
    var isInitialized: Boolean = false
        private set

    init {
        // 1. The Safety Net: Prevent the instant crashes you experienced before
        try {
            System.loadLibrary("nexa_engine") // This will bind to your C++ backend
            isInitialized = true
            Log.i(tag, "System Online: Nexa native engine loaded successfully.")
        } catch (e: UnsatisfiedLinkError) {
            Log.e(tag, "CRITICAL: Failed to link Nexa native library. Check architecture.", e)
            isInitialized = false
        } catch (e: SecurityException) {
            Log.e(tag, "CRITICAL: Security exception loading library.", e)
            isInitialized = false
        } catch (e: Exception) {
            Log.e(tag, "CRITICAL: Unexpected error during initialization.", e)
            isInitialized = false
        }
    }

    // --- Dynamic Model Lifecycle Management ---

    fun loadGeneralBrain(modelPath: String): Boolean {
        if (!isInitialized) return false
        Log.i(tag, "Loading General Reasoning Brain into memory: $modelPath")
        // TODO: Map to Nexa JNI method to load the conversational model
        return true
    }

    fun loadCodeGenerator(modelPath: String): Boolean {
        if (!isInitialized) return false
        Log.i(tag, "Allocating S25 NPU/GPU for Code Generation Model: $modelPath")
        // TODO: Map to Nexa JNI method to load the coding model
        return true
    }

    fun unloadCodeGenerator() {
        if (!isInitialized) return
        Log.i(tag, "Task Complete: Unloading Code Generation Model to free RAM.")
        // TODO: Map to Nexa JNI method to flush the coding model from memory
    }

    // 2. The Singleton Pattern: Guarantees strict memory control
    companion object {
        @Volatile
        private var INSTANCE: NexaEngine? = null

        fun getInstance(context: Context): NexaEngine {
            return INSTANCE ?: synchronized(this) {
                // Use applicationContext to prevent Activity memory leaks
                INSTANCE ?: NexaEngine(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
