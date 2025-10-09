cmake_minimum_required(VERSION 3.22.1)
project("realtimeedgedetection")

# This finds the OpenCV package using the path from build.gradle.kts
find_package(OpenCV REQUIRED)

add_library(realtimeedgedetection SHARED native-lib.cpp)

find_library(log-lib log)

# Link our library against the Android log, OpenCV, AND the shared C++ library
target_link_libraries(
        realtimeedgedetection
        ${log-lib}
        ${OpenCV_LIBS}
        c++_shared # <--- THIS IS THE FIX
)