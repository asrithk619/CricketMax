cmake_minimum_required(VERSION 3.16)
project(cricmax_analyzer LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

find_package(OpenCV REQUIRED)

add_executable(cricmax_analyzer src/main.cpp)
target_include_directories(cricmax_analyzer PRIVATE ${OpenCV_INCLUDE_DIRS})
target_link_libraries(cricmax_analyzer PRIVATE ${OpenCV_LIBS})
