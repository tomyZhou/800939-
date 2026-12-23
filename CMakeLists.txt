cmake_minimum_required(VERSION 3.8)

option(APP_NAME "Project Name" "CocosPorting")
project(${APP_NAME} CXX)
set(CC_LIB_NAME cocos)  #设置名字
set(CC_PROJECT_DIR app)  #设置目录
set(CC_PROJ_SOURCES)
set(CC_COMMON_SOURCES)
set(CC_ALL_SOURCES)

list(APPEND CC_PROJ_SOURCES
        ${CMAKE_CURRENT_LIST_DIR}/device/src/main/cpp/device.cpp
        ${CMAKE_CURRENT_LIST_DIR}/device/src/main/cpp/init.cpp
        ${CMAKE_CURRENT_LIST_DIR}/device/src/main/cpp/adu.cpp
        ${CMAKE_CURRENT_LIST_DIR}/device/src/main/cpp/tz.cpp
        ${CMAKE_CURRENT_LIST_DIR}/device/src/main/cpp/strut.cpp
        ${CMAKE_CURRENT_LIST_DIR}/device/src/main/cpp/uz.cpp
        ${CMAKE_CURRENT_LIST_DIR}/device/src/main/cpp/doa.cpp
)

include(${CMAKE_CURRENT_LIST_DIR}/../common/CMakeLists.txt)



cc_android_before_target(${CC_LIB_NAME})
add_library(${CC_LIB_NAME} SHARED ${CC_ALL_SOURCES})
cc_android_after_target(${CC_LIB_NAME})
add_definitions(-D_LIBCPP_ENABLE_CXX17_REMOVED_UNARY_BINARY_FUNCTION)
#-D 选项用于定义宏。
#_LIBCPP_ENABLE_CXX17_REMOVED_UNARY_BINARY_FUNCTION 是一个特定的宏，它在C++17标准中被标记为已移除的功能。启用这个宏可以让这些功能在某些libc++的实现中重新可用。例如，这可能包括重新启用std::unary_function和std::binary_function，这两个模板在C++17中已被标记为过时（deprecated），并且在未来的标准中可能会被移除。
#