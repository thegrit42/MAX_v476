#include <jni.h>
#include <android/log.h>

// Define a logging tag so we can see C++ outputs in the Android logs
#define LOG_TAG "Max_Native_CPP"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

/**
 * This is the very first function Android calls when NexaEngine.kt runs:
 * System.loadLibrary("nexa_engine")
 */
extern "C" JNIEXPORT jint JNICALL
JNI_OnLoad(JavaVM* vm, void* reserved) {
    // If this prints, the bridge is successfully connected!
    LOGI("System Online: C++ JNI Bridge Initialized Successfully.");
    
    // Return the required JNI version
    return JNI_VERSION_1_6;
}
