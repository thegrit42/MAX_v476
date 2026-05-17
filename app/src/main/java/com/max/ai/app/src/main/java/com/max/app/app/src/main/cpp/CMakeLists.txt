# Set the minimum CMake version required by Android
cmake_minimum_required(VERSION 3.22.1)

# Name our C++ project exactly what Kotlin is looking for
project("nexa_engine")

# Create a shared library from our C++ source file
add_library(${CMAKE_PROJECT_NAME} SHARED
            nexa_engine.cpp)

# Find the standard Android logging library
find_library(log-lib log)

# Link the logging library to our engine so Max can print logs from C++
target_link_libraries(${CMAKE_PROJECT_NAME}
                      ${log-lib})
