cmake_minimum_required(VERSION 3.22.1)
project("realtimeedgedetection")

# This tells CMake to look for the OpenCV configuration files in the path
# we provided in build.gradle.kts.
find_package(OpenCV REQUIRED)

add_library(realtimeedgedetection SHARED native-lib.cpp)

find_library(log-lib log)

# Now, link our library against both the Android log library AND OpenCV.
# ${OpenCV_LIBS} is a variable automatically created by find_package
# that contains the list of necessary OpenCV library files.
target_link_libraries(
        realtimeedgedetection
        ${log-lib}
        ${OpenCV_LIBS}
)