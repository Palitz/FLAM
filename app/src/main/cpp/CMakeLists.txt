# Sets the minimum version of CMake required to build your native library.
# This ensures that a certain set of CMake features is available to your build.
cmake_minimum_required(VERSION 3.22.1)

# Declares the project name.
project("realtimeedgedetection")

# Adds a library to the project.
#
# The first argument is the name of the target library.
# Here, "realtimeedgedetection" must match the name used in System.loadLibrary() in Kotlin.
#
# SHARED means the library will be compiled as a shared object (.so file).
#
# The last argument is the list of source files to compile into the library.
add_library(realtimeedgedetection SHARED native-lib.cpp)

# Specifies a path to an NDK library that you want to link to.
#
# The first argument is the name of the variable that will hold the path to the library.
# Here, we are looking for the Android logging library.
find_library(log-lib log)

# Links your native library against other libraries.
#
# Here, we are linking our "realtimeedgedetection" library to the Android logging
# library found by the find_library command. This is necessary to use functions
# like __android_log_print.
target_link_libraries(realtimeedgedetection ${log-lib})