#include <jni.h>
#include <android/log.h>
#include <cstdint>
#include <opencv2/opencv.hpp>

#define TAG "NativeLib"

extern "C" JNIEXPORT jbyteArray JNICALL // Return type changed to jbyteArray
Java_com_example_realtimeedgedetection_MainActivity_processFrame(
        JNIEnv* env,
        jobject /* this */,
        jobject buffer,
        jint width,
        jint height) {

    auto pixels = static_cast<uint8_t*>(env->GetDirectBufferAddress(buffer));
    if (pixels == nullptr) {
        __android_log_print(ANDROID_LOG_ERROR, TAG, "Failed to get buffer address.");
        return nullptr;
    }

    cv::Mat rgbaMat(height, width, CV_8UC4, pixels);
    cv::Mat grayMat;

    cv::cvtColor(rgbaMat, grayMat, cv::COLOR_RGBA2GRAY);
    cv::Canny(grayMat, grayMat, 80, 100);
    cv::cvtColor(grayMat, rgbaMat, cv::COLOR_GRAY2RGBA);

    // --- NEW CODE TO RETURN THE RESULT ---

    // 1. Calculate the total size of the image buffer (width * height * 4 channels)
    int bufferSize = width * height * 4;

    // 2. Create a new Java byte array to hold the result
    jbyteArray resultArray = env->NewByteArray(bufferSize);
    if (resultArray == nullptr) {
        __android_log_print(ANDROID_LOG_ERROR, TAG, "Failed to create new jbyteArray.");
        return nullptr;
    }

    // 3. Get a pointer to the raw data of the Java byte array
    jbyte* resultPtr = env->GetByteArrayElements(resultArray, nullptr);

    // 4. Copy the pixel data from our processed cv::Mat into the Java byte array
    memcpy(resultPtr, rgbaMat.data, bufferSize);

    // 5. Release the pointer and tell the JVM to copy the data back
    env->ReleaseByteArrayElements(resultArray, resultPtr, 0);

    // 6. Return the Java byte array
    return resultArray;
}