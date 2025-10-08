#include <jni.h>
#include <android/log.h>
#include <cstdint> // Required for uint8_t

// Define a logging tag for Logcat filtering
#define TAG "NativeLib"

extern "C" JNIEXPORT void JNICALL
// This function name MUST match your package name and class name.
// Dots are replaced with underscores.
// com.example.realtimeedgedetection -> com_example_realtimeedgedetection
Java_com_example_realtimeedgedetection_MainActivity_processFrame(
        JNIEnv* env,
        jobject /* this */,
        jobject buffer, // This is the java.nio.ByteBuffer
        jint width,
        jint height) {

    // Get a direct pointer to the raw pixel data from the ByteBuffer.
    // The data is sent from CameraX as an RGBA_8888 frame.
    auto pixels = static_cast<uint8_t*>(env->GetDirectBufferAddress(buffer));

    // Check if we successfully got the pointer.
    if (pixels == nullptr) {
        // Log an error if we failed.
        __android_log_print(ANDROID_LOG_ERROR, TAG, "Failed to get buffer address.");
        return;
    }

    // This is the verification step.
    // We log the dimensions of the frame we received in C++ to confirm the JNI bridge is working.
    __android_log_print(ANDROID_LOG_INFO, TAG, "Frame received in C++. Dimensions: %dx%d", width, height);

    // In the next step, we will wrap these 'pixels' with an OpenCV Mat
    // and perform image processing right here.
}