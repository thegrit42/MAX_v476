package com.max.ai

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Elite Router: Max's decision-making center.
 * Decides whether to use the General Brain or spool up the Code Generator.
 */
class ModelManager(private val engine: NexaEngine) {

    private val tag = "Max_ModelManager"

    // We will inject the exact file paths here once we handle Android storage permissions
    private var generalModelPath: String = ""
    private var codeModelPath: String = ""

    fun setModelPaths(generalPath: String, codePath: String) {
        this.generalModelPath = generalPath
        this.codeModelPath = codePath
        Log.i(tag, "Model paths registered. General: $generalPath | Code: $codePath")
    }

    /**
     * Initializes the General Brain so Max is ready to chat immediately.
     * We run this on a background thread (Dispatchers.IO) so it doesn't freeze your UI.
     */
    suspend fun bootSequence(): Boolean = withContext(Dispatchers.IO) {
        if (generalModelPath.isEmpty()) {
            Log.e(tag, "Boot Failure: General model path is missing.")
            return@withContext false
        }
        return@withContext engine.loadGeneralBrain(generalModelPath)
    }

    /**
     * Max intercepts a request and decides he needs to write code.
     * This temporarily loads the Code model, generates the script, and unloads it.
     */
    suspend fun generateCode(prompt: String): String = withContext(Dispatchers.IO) {
        Log.i(tag, "Max requires code generation. Spooling up coding model...")
        
        val isLoaded = engine.loadCodeGenerator(codeModelPath)
        if (!isLoaded) {
            return@withContext "Error: Max failed to allocate NPU/GPU for the coding model."
        }

        // TODO: Pass the prompt to the Nexa engine and await the generated code
        val generatedCode = "// Simulated AI Code Output for: $prompt\nfun helloMax() { }"

        // CRITICAL: Immediately flush the coding model from the S25's RAM when finished
        engine.unloadCodeGenerator()
        
        return@withContext generatedCode
    }
}
