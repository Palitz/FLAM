#include <jni.h>
#include <android/log.h>
#include <cstdint>

// Include the main OpenCV header
#include <opencv2/opencv.hpp>

#define TAG "NativeLib"

extern "C" JNIEXPORT void JNICALL
Java_com_example_realtimeedgedetection_MainActivity_processFrame(
        JNIEnv* env,
        jobject /* this */,
        jobject buffer,
        jint width,
        jint height) {

    auto pixels = static_cast<uint8_t*>(env->GetDirectBufferAddress(buffer));
    if (pixels == nullptr) {
        __android_log_print(ANDROID_LOG_ERROR, TAG, "Failed to get buffer address.");
        return;
    }

    // 1. WRAP THE INCOMING DATA IN AN OPENCV Mat
    // Create an OpenCV Mat header that points directly to the pixel data.
    cv::Mat rgbaMat(height, width, CV_8UC4, pixels);

    // Create a Mat for the grayscale image
    cv::Mat grayMat;

    // 2. PERFORM IMAGE PROCESSING (EDGE DETECTION)
    // Convert the RGBA image to grayscale for the Canny algorithm.
    cv::cvtColor(rgbaMat, grayMat, cv::COLOR_RGBA2GRAY);

    // Apply Canny Edge Detection.
    cv::Canny(grayMat, grayMat, 80, 100);

    // 3. CONVERT THE RESULT BACK TO RGBA
    // Convert the single-channel Canny output back to a 4-channel RGBA image
    // so it can be displayed. We write the result directly back into the original rgbaMat.
    cv::cvtColor(grayMat, rgbaMat, cv::COLOR_GRAY2RGBA);

}